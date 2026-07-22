import axios from 'axios'

const api = axios.create({
  baseURL: '/aicode',
  timeout: 30000
})

/**
 * 生成新的会话 memoryId
 */
export function createMemoryId() {
  return Math.floor(Math.random() * 900000) + 100000
}

/**
 * 通过 SSE 流式调用聊天接口
 * @param {number} memoryId - 会话 ID
 * @param {string} question - 用户问题
 * @param {object} callbacks - 回调函数
 * @param {(chunk: string) => void} callbacks.onMessage - 收到数据块
 * @param {() => void} callbacks.onComplete - 流结束
 * @param {(error: Error) => void} callbacks.onError - 发生错误
 * @returns {() => void} 取消连接的函数
 */
export function chatWithStream(memoryId, question, { onMessage, onComplete, onError }) {
  const params = new URLSearchParams({
    memoryId: String(memoryId),
    question
  })
  const url = `/api/aicode/iai/chatWithStream?${params.toString()}`

  const controller = new AbortController()

  fetch(url, {
    signal: controller.signal,
    headers: {
      Accept: 'text/event-stream'
    }
  })
    .then(async (response) => {
      if (!response.ok) {
        throw new Error(`请求失败: ${response.status}`)
      }

      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })
        const lines = buffer.split('\n')
        buffer = lines.pop() || ''

        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.slice(5).trimStart()
            if (data) {
              onMessage?.(data)
            }
          }
        }
      }

      if (buffer.startsWith('data:')) {
        const data = buffer.slice(5).trimStart()
        if (data) {
          onMessage?.(data)
        }
      }

      onComplete?.()
    })
    .catch((err) => {
      if (err.name !== 'AbortError') {
        onError?.(err)
      }
    })

  return () => controller.abort()
}

export default api
