const BASE_URL = 'http://localhost:8080'

const request = (url, options = {}) => {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + url,
      method: (options.method || 'GET').toUpperCase(),
      data: options.data,
      header: {
        'Content-Type': 'application/json',
        ...options.header
      },
      success(res) {
        if (res.statusCode === 200) {
          const body = res.data
          if (body.code === 0) {
            resolve(body.data)
          } else {
            uni.showToast({ title: body.msg || '请求失败', icon: 'none' })
            reject(new Error(body.msg || '请求失败'))
          }
        } else {
          uni.showToast({ title: '网络异常', icon: 'none' })
          reject(new Error('网络异常'))
        }
      },
      fail(err) {
        uni.showToast({ title: '网络连接失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

export default request
