<template>
  <div class="monitor-wrapper">
    <!-- 必须有 controls，或者 autoplay + muted 组合 -->
    <video
        ref="videoRef"
        class="video-element"
        controls
        autoplay
        playsinline
    ></video>
    <div v-if="errorMsg" class="error-overlay">{{ errorMsg }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import Hls from 'hls.js'

const props = defineProps({
  url: {
    type: String,
    required: true
  }
})

const videoRef = ref(null)
const errorMsg = ref('')
let hlsInstance = null

const initPlayer = () => {
  const video = videoRef.value
  const streamUrl = props.url

  console.log('开始初始化播放器, 地址:', streamUrl)

  if (!streamUrl) {
    errorMsg.value = '监控地址为空'
    return
  }

  // 1. 销毁旧实例
  if (hlsInstance) {
    hlsInstance.destroy()
    hlsInstance = null
  }

  // 2. 检查浏览器是否支持 HLS.js
  if (Hls.isSupported()) {
    hlsInstance = new Hls({
      enableWorker: true,
      lowLatencyMode: true,
      manifestLoadingMaxRetry: 10,
      levelLoadingMaxRetry: 10,
    })

    hlsInstance.loadSource(streamUrl)
    hlsInstance.attachMedia(video)

    hlsInstance.on(Hls.Events.MANIFEST_PARSED, () => {
      console.log('HLS清单解析成功，尝试播放...')
      video.play().catch(e => {
        console.warn('带声自动播放被拦截，已切换为静音播放，请手动开启声音:', e)
        video.muted = true; // 先静音以保证画面能出来
        video.play();
      })
    })

    // 监听错误
    hlsInstance.on(Hls.Events.ERROR, (event, data) => {
      console.error('Hls.js 报错:', data)
      if (data.fatal) {
        switch (data.type) {
          case Hls.ErrorTypes.NETWORK_ERROR:
            console.error('网络错误，尝试重连...')
            hlsInstance.startLoad()
            break;
          case Hls.ErrorTypes.MEDIA_ERROR:
            console.error('媒体错误，尝试修复...')
            hlsInstance.recoverMediaError()
            break;
          default:
            console.error('不可恢复错误')
            errorMsg.value = '视频加载失败，请刷新'
            hlsInstance.destroy()
            break;
        }
      }
    })
  }
  // 3. 针对 Safari 的原生支持
  else if (video.canPlayType('application/vnd.apple.mpegurl')) {
    video.src = streamUrl
    video.addEventListener('loadedmetadata', () => {
      video.play()
    })
  } else {
    errorMsg.value = '您的浏览器不支持 HLS 播放'
  }
}

// 监听 URL 变化，解决切换页面或老人时画面不更新的问题
watch(() => props.url, (newVal) => {
  if (newVal) {
    nextTick(() => initPlayer())
  }
}, { immediate: true })

onMounted(() => {
  nextTick(() => initPlayer())
})

onBeforeUnmount(() => {
  if (hlsInstance) {
    hlsInstance.destroy()
  }
})
</script>

<style scoped>
.monitor-wrapper {
  position: relative;
  width: 100%;
  height: 300px;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
}
.video-element {
  width: 100%;
  height: 100%;
  object-fit: contain;
}
.error-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ff4d4f;
  background: rgba(0, 0, 0, 0.7);
  z-index: 10;
}
</style>