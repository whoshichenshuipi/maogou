<template>
  <div ref="containerRef" class="viewer-3d">
    <!-- SVG 连接线和标签 -->
    <svg 
      v-if="labelPosition"
      class="label-overlay"
      :width="svgSize.width"
      :height="svgSize.height"
    >
      <!-- 连接线 -->
      <line
        :x1="labelPosition.start.x"
        :y1="labelPosition.start.y"
        :x2="labelPosition.end.x"
        :y2="labelPosition.end.y"
        stroke="#44ff88"
        stroke-width="2"
        stroke-dasharray="5,5"
        class="connect-line"
      />
      <!-- 起点圆点 -->
      <circle
        :cx="labelPosition.start.x"
        :cy="labelPosition.start.y"
        r="4"
        fill="#44ff88"
        class="start-dot"
      />
    </svg>
    
    <!-- 部位信息卡片 -->
    <div 
      v-if="labelPosition && selectedPartInfo"
      class="part-label"
      :style="{
        left: labelPosition.end.x + 'px',
        top: labelPosition.end.y + 'px'
      }"
    >
      <div class="label-header">
        <span class="label-icon">{{ getPartIcon(selectedPartInfo.nameEn) }}</span>
        <span class="label-name">{{ selectedPartInfo.name }}</span>
      </div>
      <div class="label-desc">{{ getPartDescription(selectedPartInfo.nameEn) }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls'

const props = defineProps({
  viewMode: {
    type: String,
    default: 'normal'
  },
  isRotating: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['partClicked'])

const containerRef = ref<HTMLDivElement>()
let scene: THREE.Scene
let camera: THREE.PerspectiveCamera
let renderer: THREE.WebGLRenderer
let controls: OrbitControls
let cat: THREE.Group
let animationId: number
let raycaster: THREE.Raycaster
let mouse: THREE.Vector2
let selectedPart: THREE.Mesh | null = null
let originalMaterials: Map<THREE.Mesh, THREE.Material> = new Map()

// 标签相关状态
const labelPosition = ref<any>(null)
const selectedPartInfo = ref<any>(null)
const svgSize = ref({ width: 0, height: 0 })

// 初始化3D场景
const init3DScene = () => {
  if (!containerRef.value) return
  
  // 创建场景
  scene = new THREE.Scene()
  // 透明背景，让CSS背景色显示
  scene.background = null
  
  // 创建相机
  const width = containerRef.value.clientWidth
  const height = containerRef.value.clientHeight
  camera = new THREE.PerspectiveCamera(75, width / height, 0.1, 1000)
  camera.position.set(0, 0, 4)
  
  // 创建渲染器
  renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
  renderer.setSize(width, height)
  renderer.outputColorSpace = THREE.SRGBColorSpace
  containerRef.value.appendChild(renderer.domElement)
  
  // 添加控制器
  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.minDistance = 2
  controls.maxDistance = 10
  
  // 初始化射线检测器和鼠标位置
  raycaster = new THREE.Raycaster()
  mouse = new THREE.Vector2()
  
  // 添加环境光
  const ambientLight = new THREE.AmbientLight(0xffffff, 0.5)
  scene.add(ambientLight)
  
  // 主光源
  const directionalLight = new THREE.DirectionalLight(0xfff8e1, 1)
  directionalLight.position.set(5, 8, 5)
  scene.add(directionalLight)
  
  // 补光
  const fillLight = new THREE.DirectionalLight(0x88ccff, 0.3)
  fillLight.position.set(-5, 3, -5)
  scene.add(fillLight)
  
  // 边缘光
  const rimLight = new THREE.DirectionalLight(0xffffff, 0.5)
  rimLight.position.set(0, 3, -5)
  scene.add(rimLight)
  
  // 创建猫咪模型
  createCatModel()
  
  // 添加点击事件监听
  renderer.domElement.addEventListener('click', onCanvasClick)
  
  // 开始动画循环
  animate()
}

// 处理画布点击事件
const onCanvasClick = (event: MouseEvent) => {
  if (!containerRef.value) return
  
  // 计算鼠标在标准化设备坐标中的位置
  const rect = containerRef.value.getBoundingClientRect()
  mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
  mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1
  
  // 更新射线
  raycaster.setFromCamera(mouse, camera)
  
  // 检测相交的物体
  const intersects = raycaster.intersectObjects(cat.children, true)
  
  if (intersects.length > 0) {
    const clickedObject = intersects[0].object as THREE.Mesh
    
    // 查找带有partName的对象
    let targetObject: THREE.Mesh | null = null
    let current: THREE.Object3D = clickedObject
    
    while (current && !targetObject) {
      if (current instanceof THREE.Mesh && current.userData.partName) {
        targetObject = current
        break
      }
      current = current.parent!
    }
    
    if (targetObject) {
      // 取消之前选中的部位
      if (selectedPart && selectedPart !== targetObject) {
        resetPartHighlight(selectedPart)
      }
      
      // 高亮新选中的部位
      if (selectedPart === targetObject) {
        // 如果点击同一部位，取消高亮
        resetPartHighlight(targetObject)
        selectedPart = null
        labelPosition.value = null
        selectedPartInfo.value = null
        emit('partClicked', null)
      } else {
        highlightPart(targetObject)
        selectedPart = targetObject
        // 更新标签位置
        updateLabelPosition()
        emit('partClicked', {
          name: targetObject.userData.partName,
          nameEn: targetObject.userData.partNameEn
        })
      }
    }
  }
}

// 高亮部位
const highlightPart = (part: THREE.Mesh) => {
  if (part.material instanceof THREE.Material) {
    const highlightMaterial = (part.material as THREE.MeshStandardMaterial).clone()
    highlightMaterial.emissive = new THREE.Color(0x44ff88)
    highlightMaterial.emissiveIntensity = 0.5
    part.material = highlightMaterial
  }
}

// 重置部位高亮
const resetPartHighlight = (part: THREE.Mesh) => {
  const originalMaterial = originalMaterials.get(part)
  if (originalMaterial) {
    part.material = originalMaterial.clone()
  }
}

// 将3D坐标转换为2D屏幕坐标
const get2DPosition = (object: THREE.Object3D) => {
  if (!containerRef.value) return null
  
  const vector = new THREE.Vector3()
  object.getWorldPosition(vector)
  vector.project(camera)
  
  const rect = containerRef.value.getBoundingClientRect()
  const x = (vector.x * 0.5 + 0.5) * rect.width
  const y = (-(vector.y * 0.5) + 0.5) * rect.height
  
  return { x, y }
}

// 更新标签位置
const updateLabelPosition = () => {
  if (!selectedPart || !containerRef.value) {
    labelPosition.value = null
    selectedPartInfo.value = null
    return
  }
  
  const rect = containerRef.value.getBoundingClientRect()
  svgSize.value = { width: rect.width, height: rect.height }
  
  // 获取部位的3D位置
  const startPos = get2DPosition(selectedPart)
  if (!startPos) return
  
  // 计算标签终点位置（右上角）
  const endX = rect.width - 20
  const endY = 60
  
  labelPosition.value = {
    start: startPos,
    end: { x: endX, y: endY }
  }
  
  selectedPartInfo.value = {
    name: selectedPart.userData.partName,
    nameEn: selectedPart.userData.partNameEn
  }
}

// 获取部位图标
const getPartIcon = (nameEn: string) => {
  const icons: Record<string, string> = {
    'body': '🐱',
    'belly': '🤍',
    'head': '😺',
    'eyes': '👁️',
    'ears': '👂',
    'nose': '👃',
    'teeth': '🦷',
    'heart': '❤️',
    'lungs': '🫁',
    'skeleton': '🦴',
    'legs': '🦵',
    'tail': '🐾',
    'paws': '🐾'
  }
  return icons[nameEn.toLowerCase()] || '📍'
}

// 获取部位描述
const getPartDescription = (nameEn: string) => {
  const descriptions: Record<string, string> = {
    'body': '猫咪的主要躯干部位，包含重要的内脏器官',
    'belly': '柔软的腹部，触感温暖，是猫咪的敏感区域',
    'head': '包含大脑、感官器官的重要部位',
    'eyes': '猫咪拥有优秀的夜视能力，可以看清黑暗中的物体',
    'ears': '灵敏的听觉器官，可以180度旋转捕捉声音',
    'nose': '嗅觉灵敏，比人类强14倍，用于识别气味和追踪',
    'teeth': '锋利的犬齿和臼齿，用于撕咬食物和自卫',
    'heart': '循环系统的核心，每分钟跳动120-140次',
    'lungs': '呼吸器官，为身体提供氧气',
    'skeleton': '由230块骨头组成，提供支撑和保护',
    'legs': '强壮的腿部肌肉，提供跳跃和奔跑的力量',
    'tail': '用于保持平衡和表达情绪',
    'paws': '柔软的肉垫，用于无声行走和减震'
  }
  return descriptions[nameEn.toLowerCase()] || '点击查看详细信息'
}

// 创建精细的猫咪模型
const createCatModel = () => {
  cat = new THREE.Group()
  
  // 材质定义
  const furColor = 0xffa756  // 橙色毛发
  const bellyColor = 0xffd4a3  // 浅色肚皮
  const noseColor = 0xff8899  // 粉色鼻子
  const eyeColor = 0x44ff88  // 绿色眼睛
  
  const furMaterial = new THREE.MeshStandardMaterial({ 
    color: furColor,
    roughness: 0.85,
    metalness: 0.1,
    flatShading: false
  })
  
  const bellyMaterial = new THREE.MeshStandardMaterial({ 
    color: bellyColor,
    roughness: 0.9,
    metalness: 0.05
  })
  
  // 添加条纹材质
  const stripeMaterial = new THREE.MeshStandardMaterial({ 
    color: 0xcc7744,
    roughness: 0.85,
    metalness: 0.1
  })
  
  // === 身体 ===
  const bodyGeometry = new THREE.SphereGeometry(0.8, 32, 32)
  bodyGeometry.scale(1.4, 1, 1)  // 拉长
  const body = new THREE.Mesh(bodyGeometry, furMaterial)
  body.position.set(0, 0, 0)
  body.userData = { partName: '身体', partNameEn: 'body' }
  originalMaterials.set(body, furMaterial.clone())
  cat.add(body)
  
  // 肚皮
  const bellyGeometry = new THREE.SphereGeometry(0.6, 32, 32)
  bellyGeometry.scale(1.2, 0.8, 0.8)
  const belly = new THREE.Mesh(bellyGeometry, bellyMaterial)
  belly.position.set(0, -0.3, 0)
  belly.userData = { partName: '腹部', partNameEn: 'belly' }
  originalMaterials.set(belly, bellyMaterial.clone())
  cat.add(belly)
  
  // 背部条纹
  const stripePositions = [
    [0.3, 0.3, 0],
    [0, 0.35, 0],
    [-0.3, 0.3, 0]
  ]
  
  stripePositions.forEach(pos => {
    const stripeGeometry = new THREE.SphereGeometry(0.15, 16, 16)
    stripeGeometry.scale(2, 0.3, 0.7)
    const stripe = new THREE.Mesh(stripeGeometry, stripeMaterial)
    stripe.position.set(pos[0], pos[1], pos[2])
    stripe.rotation.z = Math.PI / 8
    cat.add(stripe)
  })
  
  // === 头部 ===
  const headGroup = new THREE.Group()
  headGroup.userData = { partName: '头部', partNameEn: 'head' }
  
  // 主头部
  const headGeometry = new THREE.SphereGeometry(0.55, 32, 32)
  const head = new THREE.Mesh(headGeometry, furMaterial)
  head.userData = { partName: '头部', partNameEn: 'head' }
  originalMaterials.set(head, furMaterial.clone())
  headGroup.add(head)
  
  // 脸颊（左右两侧）
  const cheekGeometry = new THREE.SphereGeometry(0.28, 32, 32)
  const leftCheek = new THREE.Mesh(cheekGeometry, furMaterial)
  leftCheek.position.set(0.25, -0.15, 0.35)
  headGroup.add(leftCheek)
  
  const rightCheek = new THREE.Mesh(cheekGeometry, furMaterial)
  rightCheek.position.set(0.25, -0.15, -0.35)
  headGroup.add(rightCheek)
  
  // 嘴部区域
  const snoutGeometry = new THREE.SphereGeometry(0.18, 32, 32)
  const snout = new THREE.Mesh(snoutGeometry, bellyMaterial)
  snout.position.set(0.45, -0.1, 0)
  snout.scale.set(1, 0.8, 0.8)
  headGroup.add(snout)
  
  // 鼻子
  const noseGeometry = new THREE.SphereGeometry(0.08, 16, 16)
  const noseMaterial = new THREE.MeshStandardMaterial({ color: noseColor })
  const nose = new THREE.Mesh(noseGeometry, noseMaterial)
  nose.position.set(0.58, -0.05, 0)
  nose.scale.set(0.8, 0.6, 1)
  nose.userData = { partName: '鼻子', partNameEn: 'nose' }
  originalMaterials.set(nose, noseMaterial.clone())
  headGroup.add(nose)
  
  // === 耳朵 ===
  const earGeometry = new THREE.ConeGeometry(0.22, 0.45, 4)
  
  const leftEar = new THREE.Mesh(earGeometry, furMaterial)
  leftEar.name = 'leftEar'
  leftEar.position.set(-0.15, 0.5, 0.3)
  leftEar.rotation.z = -0.3
  leftEar.userData = { partName: '耳朵', partNameEn: 'ears' }
  originalMaterials.set(leftEar, furMaterial.clone())
  headGroup.add(leftEar)
  
  const rightEar = new THREE.Mesh(earGeometry, furMaterial)
  rightEar.name = 'rightEar'
  rightEar.position.set(-0.15, 0.5, -0.3)
  rightEar.rotation.z = -0.3
  rightEar.userData = { partName: '耳朵', partNameEn: 'ears' }
  originalMaterials.set(rightEar, furMaterial.clone())
  headGroup.add(rightEar)
  
  // 耳朵内部（粉色）
  const innerEarGeometry = new THREE.ConeGeometry(0.12, 0.3, 4)
  const innerEarMaterial = new THREE.MeshStandardMaterial({ color: 0xffccdd })
  
  const leftInnerEar = new THREE.Mesh(innerEarGeometry, innerEarMaterial)
  leftInnerEar.position.set(-0.13, 0.48, 0.3)
  leftInnerEar.rotation.z = -0.3
  headGroup.add(leftInnerEar)
  
  const rightInnerEar = new THREE.Mesh(innerEarGeometry, innerEarMaterial)
  rightInnerEar.position.set(-0.13, 0.48, -0.3)
  rightInnerEar.rotation.z = -0.3
  headGroup.add(rightInnerEar)
  
  // === 眼睛 ===
  const eyeGeometry = new THREE.SphereGeometry(0.12, 32, 32)
  const eyeMaterial = new THREE.MeshStandardMaterial({ 
    color: eyeColor,
    emissive: eyeColor,
    emissiveIntensity: 0.5
  })
  
  const leftEye = new THREE.Mesh(eyeGeometry, eyeMaterial)
  leftEye.position.set(0.42, 0.15, 0.28)
  leftEye.scale.set(1, 1.2, 0.8)
  leftEye.userData = { partName: '眼睛', partNameEn: 'eyes' }
  originalMaterials.set(leftEye, eyeMaterial.clone())
  headGroup.add(leftEye)
  
  const rightEye = new THREE.Mesh(eyeGeometry, eyeMaterial)
  rightEye.position.set(0.42, 0.15, -0.28)
  rightEye.scale.set(1, 1.2, 0.8)
  rightEye.userData = { partName: '眼睛', partNameEn: 'eyes' }
  originalMaterials.set(rightEye, eyeMaterial.clone())
  headGroup.add(rightEye)
  
  // 瞳孔
  const pupilGeometry = new THREE.SphereGeometry(0.06, 16, 16)
  const pupilMaterial = new THREE.MeshStandardMaterial({ color: 0x000000 })
  
  const leftPupil = new THREE.Mesh(pupilGeometry, pupilMaterial)
  leftPupil.position.set(0.5, 0.15, 0.28)
  leftPupil.scale.set(1, 1.5, 1)
  headGroup.add(leftPupil)
  
  const rightPupil = new THREE.Mesh(pupilGeometry, pupilMaterial)
  rightPupil.position.set(0.5, 0.15, -0.28)
  rightPupil.scale.set(1, 1.5, 1)
  headGroup.add(rightPupil)
  
  // 胡须
  const whiskerMaterial = new THREE.LineBasicMaterial({ color: 0x333333 })
  const whiskerPositions = [
    [[0.5, 0, 0.35], [1.2, 0.1, 0.6]],
    [[0.5, -0.05, 0.35], [1.2, -0.05, 0.6]],
    [[0.5, 0, -0.35], [1.2, 0.1, -0.6]],
    [[0.5, -0.05, -0.35], [1.2, -0.05, -0.6]]
  ]
  
  whiskerPositions.forEach(([start, end]) => {
    const points = [new THREE.Vector3(...start), new THREE.Vector3(...end)]
    const whiskerGeometry = new THREE.BufferGeometry().setFromPoints(points)
    const whisker = new THREE.Line(whiskerGeometry, whiskerMaterial)
    headGroup.add(whisker)
  })
  
  headGroup.position.set(1.1, 0.4, 0)
  cat.add(headGroup)
  
  // === 腿部（更精细） ===
  const legPositions = [
    { pos: [0.5, -0.8, 0.5], name: '前左' },
    { pos: [0.5, -0.8, -0.5], name: '前右' },
    { pos: [-0.7, -0.8, 0.5], name: '后左' },
    { pos: [-0.7, -0.8, -0.5], name: '后右' }
  ]
  
  legPositions.forEach(({ pos }) => {
    const legGroup = new THREE.Group()
    
    // 大腿
    const thighGeometry = new THREE.CylinderGeometry(0.18, 0.15, 0.5, 16)
    const thigh = new THREE.Mesh(thighGeometry, furMaterial)
    thigh.position.set(0, 0.15, 0)
    legGroup.add(thigh)
    
    // 小腿
    const calfGeometry = new THREE.CylinderGeometry(0.12, 0.1, 0.45, 16)
    const calf = new THREE.Mesh(calfGeometry, furMaterial)
    calf.position.set(0, -0.3, 0)
    legGroup.add(calf)
    
    // 爪子
    const pawGeometry = new THREE.SphereGeometry(0.14, 16, 16)
    pawGeometry.scale(1, 0.5, 1.2)
    const paw = new THREE.Mesh(pawGeometry, furMaterial)
    paw.position.set(0, -0.58, 0.05)
    paw.userData = { partName: '爪子', partNameEn: 'paws' }
    originalMaterials.set(paw, furMaterial.clone())
    legGroup.add(paw)
    
    // 脚垫（粉色）
    const padMaterial = new THREE.MeshStandardMaterial({ 
      color: 0xff99aa,
      roughness: 0.7
    })
    const padGeometry = new THREE.SphereGeometry(0.08, 16, 16)
    padGeometry.scale(1, 0.3, 1)
    const pad = new THREE.Mesh(padGeometry, padMaterial)
    pad.position.set(0, -0.65, 0.08)
    legGroup.add(pad)
    
    // 脚趾（4个小垫）
    const toePositions = [
      [0.06, -0.63, 0.14],
      [-0.06, -0.63, 0.14],
      [0.08, -0.63, 0.05],
      [-0.08, -0.63, 0.05]
    ]
    
    toePositions.forEach(toePos => {
      const toeGeometry = new THREE.SphereGeometry(0.03, 12, 12)
      const toe = new THREE.Mesh(toeGeometry, padMaterial)
      toe.position.set(toePos[0], toePos[1], toePos[2])
      legGroup.add(toe)
    })
    
    legGroup.position.set(pos[0], pos[1], pos[2])
    cat.add(legGroup)
  })
  
  // === 尾巴（弯曲的） ===
  const tailGroup = new THREE.Group()
  tailGroup.name = 'tail'
  
  // 尾巴曲线
  const tailCurve = new THREE.CatmullRomCurve3([
    new THREE.Vector3(0, 0, 0),
    new THREE.Vector3(-0.4, 0.3, 0),
    new THREE.Vector3(-0.6, 0.6, 0.2),
    new THREE.Vector3(-0.7, 0.9, 0.3),
    new THREE.Vector3(-0.6, 1.2, 0.2)
  ])
  
  const tailGeometry = new THREE.TubeGeometry(tailCurve, 20, 0.12, 8, false)
  const tailMesh = new THREE.Mesh(tailGeometry, furMaterial)
  tailGroup.add(tailMesh)
  
  // 尾巴尖端
  const tailTipGeometry = new THREE.SphereGeometry(0.15, 16, 16)
  const tailTip = new THREE.Mesh(tailTipGeometry, furMaterial)
  tailTip.position.set(-0.6, 1.3, 0.2)
  tailGroup.add(tailTip)
  
  // 将尾巴组添加到猫咪模型，设置在身体后方
  tailGroup.position.set(-1.1, 0, 0)
  cat.add(tailGroup)
  
  // === 牙齿 ===
  // 上排牙齿
  const toothGeometry = new THREE.BoxGeometry(0.04, 0.08, 0.04)
  const toothMaterial = new THREE.MeshStandardMaterial({ color: 0xffffff })
  
  const toothPositions = [
    [0.54, -0.15, 0.12],
    [0.54, -0.15, -0.12],
    [0.56, -0.13, 0.08],
    [0.56, -0.13, -0.08]
  ]
  
  toothPositions.forEach((pos, i) => {
    const tooth = new THREE.Mesh(toothGeometry, toothMaterial)
    tooth.position.set(pos[0] + 1.1, pos[1] + 0.4, pos[2])
    tooth.userData = { partName: '牙齿', partNameEn: 'teeth' }
    originalMaterials.set(tooth, toothMaterial.clone())
    cat.add(tooth)
  })
  
  // === 心脏（内部器官，半透明显示） ===
  const heartGeometry = new THREE.SphereGeometry(0.18, 16, 16)
  heartGeometry.scale(1.2, 1, 0.8)
  const heartMaterial = new THREE.MeshStandardMaterial({ 
    color: 0xff3366,
    emissive: 0xff0033,
    emissiveIntensity: 0.3,
    transparent: true,
    opacity: 0.6
  })
  const heart = new THREE.Mesh(heartGeometry, heartMaterial)
  heart.position.set(0.3, -0.1, 0)
  heart.userData = { partName: '心脏', partNameEn: 'heart' }
  originalMaterials.set(heart, heartMaterial.clone())
  cat.add(heart)
  
  // === 肺部（左右两侧） ===
  const lungGeometry = new THREE.SphereGeometry(0.15, 16, 16)
  lungGeometry.scale(1.5, 1, 0.8)
  const lungMaterial = new THREE.MeshStandardMaterial({ 
    color: 0xffaacc,
    transparent: true,
    opacity: 0.5
  })
  
  const leftLung = new THREE.Mesh(lungGeometry, lungMaterial)
  leftLung.position.set(0.15, 0.1, 0.25)
  leftLung.userData = { partName: '肺部', partNameEn: 'lungs' }
  originalMaterials.set(leftLung, lungMaterial.clone())
  cat.add(leftLung)
  
  const rightLung = new THREE.Mesh(lungGeometry, lungMaterial)
  rightLung.position.set(0.15, 0.1, -0.25)
  rightLung.userData = { partName: '肺部', partNameEn: 'lungs' }
  originalMaterials.set(rightLung, lungMaterial.clone())
  cat.add(rightLung)
  
  // === 骨骼（简化的脊椎结构） ===
  const boneGroup = new THREE.Group()
  
  // 脊椎骨（一系列连接的小圆柱）
  const vertebraGeometry = new THREE.CylinderGeometry(0.08, 0.08, 0.12, 8)
  const boneMaterial = new THREE.MeshStandardMaterial({ 
    color: 0xeeeeee,
    transparent: true,
    opacity: 0.7
  })
  
  const spinePositions = [
    [0.8, 0.15, 0],
    [0.5, 0.15, 0],
    [0.2, 0.15, 0],
    [-0.1, 0.15, 0],
    [-0.4, 0.15, 0],
    [-0.7, 0.15, 0]
  ]
  
  spinePositions.forEach((pos, i) => {
    const vertebra = new THREE.Mesh(vertebraGeometry, boneMaterial)
    vertebra.position.set(pos[0], pos[1], pos[2])
    vertebra.rotation.z = Math.PI / 2
    vertebra.userData = { partName: '骨骼', partNameEn: 'skeleton' }
    originalMaterials.set(vertebra, boneMaterial.clone())
    boneGroup.add(vertebra)
    
    // 连接骨节
    if (i < spinePositions.length - 1) {
      const connectorGeometry = new THREE.CylinderGeometry(0.04, 0.04, 0.3, 8)
      const connector = new THREE.Mesh(connectorGeometry, boneMaterial)
      connector.position.set((pos[0] + spinePositions[i+1][0]) / 2, pos[1], pos[2])
      connector.rotation.z = Math.PI / 2
      boneGroup.add(connector)
    }
  })
  
  // 肋骨
  const ribGeometry = new THREE.TorusGeometry(0.25, 0.03, 8, 12, Math.PI)
  const ribPositions = [
    [0.5, 0.15, 0],
    [0.2, 0.15, 0],
    [-0.1, 0.15, 0]
  ]
  
  ribPositions.forEach((pos) => {
    const leftRib = new THREE.Mesh(ribGeometry, boneMaterial)
    leftRib.position.set(pos[0], pos[1], pos[2])
    leftRib.rotation.set(Math.PI / 2, 0, Math.PI / 2)
    boneGroup.add(leftRib)
    
    const rightRib = new THREE.Mesh(ribGeometry, boneMaterial)
    rightRib.position.set(pos[0], pos[1], pos[2])
    rightRib.rotation.set(Math.PI / 2, 0, -Math.PI / 2)
    boneGroup.add(rightRib)
  })
  
  cat.add(boneGroup)
  
  scene.add(cat)
  cat.position.set(0, 0, 0)  // 居中位置
}

// 动画循环
let time = 0
const animate = () => {
  animationId = requestAnimationFrame(animate)
  time += 0.016
  
  if (cat) {
    // 如果启用自动旋转
    if (props.isRotating) {
      cat.rotation.y += 0.01
    }
    
    // 呼吸动画
    const breathScale = 1 + Math.sin(time * 2) * 0.02
    cat.scale.set(1, breathScale, 1)
    
    // 尾巴摆动（查找尾巴对象）
    cat.traverse((child) => {
      if (child.name === 'tail') {
        child.rotation.z = Math.sin(time * 1.5) * 0.3
      }
      // 耳朵轻微抖动
      if (child.name === 'leftEar') {
        child.rotation.x = Math.sin(time * 3) * 0.05
      }
      if (child.name === 'rightEar') {
        child.rotation.x = Math.sin(time * 3 + 1) * 0.05
      }
    })
  }
  
  controls.update()
  renderer.render(scene, camera)
  
  // 更新标签位置（如果有选中的部位）
  if (selectedPart) {
    updateLabelPosition()
  }
}

// 监听视图模式变化
watch(() => props.viewMode, (newMode) => {
  if (!cat) return
  
  cat.traverse((child) => {
    if (child instanceof THREE.Mesh) {
      if (newMode === 'xray') {
        child.material.transparent = true
        child.material.opacity = 0.5
        child.material.wireframe = false
      } else if (newMode === 'skeleton') {
        child.material.transparent = false
        child.material.opacity = 1
        child.material.wireframe = true
      } else {
        child.material.transparent = false
        child.material.opacity = 1
        child.material.wireframe = false
      }
      child.material.needsUpdate = true
    }
  })
})

// 重置视图
const resetView = () => {
  if (camera && cat) {
    camera.position.set(0, 0, 4)
    cat.rotation.set(0, 0, 0)
    controls.reset()
  }
}

// 处理窗口大小变化
const handleResize = () => {
  if (!containerRef.value || !renderer || !camera) return
  
  const width = containerRef.value.clientWidth
  const height = containerRef.value.clientHeight
  
  camera.aspect = width / height
  camera.updateProjectionMatrix()
  
  renderer.setSize(width, height)
  
  // 更新SVG尺寸
  svgSize.value = { width, height }
  
  // 如果有选中的部位，更新标签位置
  if (selectedPart) {
    updateLabelPosition()
  }
}

onMounted(() => {
  init3DScene()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (renderer) {
    renderer.domElement.removeEventListener('click', onCanvasClick)
  }
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  if (renderer && containerRef.value) {
    containerRef.value.removeChild(renderer.domElement)
  }
})

// 根据部位名称高亮部位（用于外部调用）
const highlightPartByName = (partNameEn: string) => {
  if (!cat) return
  
  // 先取消当前高亮
  if (selectedPart) {
    resetPartHighlight(selectedPart)
  }
  
  // 查找对应的部位（不区分大小写）
  let targetPart: THREE.Mesh | null = null
  const searchName = partNameEn.toLowerCase()
  
  cat.traverse((child) => {
    if (child instanceof THREE.Mesh && 
        child.userData.partNameEn && 
        child.userData.partNameEn.toLowerCase() === searchName) {
      targetPart = child
    }
  })
  
  if (targetPart) {
    // 高亮新部位
    highlightPart(targetPart)
    selectedPart = targetPart
    
    // 更新标签位置
    updateLabelPosition()
    
    // 触发事件
    emit('partClicked', {
      name: targetPart.userData.partName,
      nameEn: targetPart.userData.partNameEn
    })
  } else {
    // 如果找不到，清除选择
    selectedPart = null
    labelPosition.value = null
    selectedPartInfo.value = null
  }
}

defineExpose({
  resetView,
  highlightPartByName
})
</script>

<style scoped lang="scss">
.viewer-3d {
  width: 100%;
  height: 100%;
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  
  :deep(canvas) {
    display: block;
    border-radius: 12px;
    cursor: pointer;
  }
}

// SVG 覆盖层
.label-overlay {
  position: absolute;
  top: 0;
  left: 0;
  pointer-events: none;
  z-index: 10;
}

// 连接线动画
.connect-line {
  animation: dash 2s linear infinite;
}

@keyframes dash {
  to {
    stroke-dashoffset: -10;
  }
}

// 起点圆点动画
.start-dot {
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.6;
    transform: scale(1.3);
  }
}

// 部位标签
.part-label {
  position: absolute;
  background: linear-gradient(135deg, #44ff88 0%, #33dd77 100%);
  color: white;
  padding: 12px 16px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(68, 255, 136, 0.4);
  transform: translate(-100%, -50%);
  min-width: 200px;
  max-width: 280px;
  pointer-events: none;
  z-index: 20;
  animation: labelSlideIn 0.3s ease-out;
  
  &::before {
    content: '';
    position: absolute;
    right: -8px;
    top: 50%;
    transform: translateY(-50%);
    width: 0;
    height: 0;
    border-left: 8px solid #33dd77;
    border-top: 8px solid transparent;
    border-bottom: 8px solid transparent;
  }
  
  .label-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    
    .label-icon {
      font-size: 24px;
    }
    
    .label-name {
      font-size: 16px;
      font-weight: 600;
    }
  }
  
  .label-desc {
    font-size: 13px;
    line-height: 1.5;
    opacity: 0.95;
  }
}

@keyframes labelSlideIn {
  from {
    opacity: 0;
    transform: translate(-80%, -50%);
  }
  to {
    opacity: 1;
    transform: translate(-100%, -50%);
  }
}
</style>
