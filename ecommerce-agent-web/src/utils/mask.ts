/**
 * 脱敏工具函数
 * 用于处理敏感信息的显示
 */

/**
 * 手机号脱敏
 * 保留前三位和后四位，中间用*代替
 * 示例: 138****8888
 */
export function maskPhone(phone: string | undefined | null): string {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

/**
 * 身份证号脱敏
 * 保留前六位和后四位，中间用*代替
 * 示例: 110101********1234
 */
export function maskIdCard(idCard: string | undefined | null): string {
  if (!idCard) return ''
  return idCard.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
}

/**
 * 邮箱脱敏
 * 保留邮箱前缀的首尾字符和域名，中间用*代替
 * 示例: t***t@example.com
 */
export function maskEmail(email: string | undefined | null): string {
  if (!email) return ''
  const [prefix, domain] = email.split('@')
  if (!prefix || !domain) return email

  if (prefix.length <= 2) {
    return `*@${domain}`
  }

  const maskedPrefix = prefix[0] + '*'.repeat(prefix.length - 2) + prefix[prefix.length - 1]
  return `${maskedPrefix}@${domain}`
}

/**
 * 姓名脱敏
 * 保留姓氏，名字用*代替
 * 示例: 张**
 */
export function maskName(name: string | undefined | null): string {
  if (!name) return ''
  if (name.length <= 1) return name
  if (name.length === 2) return name[0] + '*'
  return name[0] + '*'.repeat(name.length - 1)
}

/**
 * 银行卡号脱敏
 * 保留后四位，前面用*代替
 * 示例: **** **** **** 1234
 */
export function maskBankCard(cardNo: string | undefined | null): string {
  if (!cardNo) return ''
  const last4 = cardNo.slice(-4)
  return '**** **** **** ' + last4
}

/**
 * 地址脱敏
 * 保留省市区，详细地址用*代替
 * 示例: 北京市朝阳区***
 */
export function maskAddress(address: string | undefined | null): string {
  if (!address) return ''
  // 简单处理，保留前6个字
  if (address.length <= 6) return address
  return address.slice(0, 6) + '***'
}

/**
 * 通用字符串脱敏
 * 保留首尾指定位数，中间用*代替
 */
export function maskString(str: string | undefined | null, startKeep = 2, endKeep = 2): string {
  if (!str) return ''
  if (str.length <= startKeep + endKeep) return str

  const start = str.slice(0, startKeep)
  const end = str.slice(-endKeep)
  const middleLen = str.length - startKeep - endKeep
  return start + '*'.repeat(middleLen) + end
}

/**
 * 金额脱敏
 * 显示为大写金额或模糊金额
 * 示例: ****元
 */
export function maskAmount(amount: number | undefined | null, showSuffix = true): string {
  if (amount === undefined || amount === null) return ''
  if (showSuffix) {
    return '****元'
  }
  return '****'
}

/**
 * IP地址脱敏
 * 保留前两段，后两段用*代替
 * 示例: 192.168.*.*
 */
export function maskIP(ip: string | undefined | null): string {
  if (!ip) return ''
  const parts = ip.split('.')
  if (parts.length !== 4) return ip
  return `${parts[0]}.${parts[1]}.*.*`
}

/**
 * 密码强度检测
 * 返回密码强度等级：weak(弱) / medium(中) / strong(强)
 */
export function checkPasswordStrength(password: string): 'weak' | 'medium' | 'strong' {
  let score = 0

  // 长度检测
  if (password.length >= 8) score += 1
  if (password.length >= 12) score += 1

  // 包含数字
  if (/\d/.test(password)) score += 1

  // 包含小写字母
  if (/[a-z]/.test(password)) score += 1

  // 包含大写字母
  if (/[A-Z]/.test(password)) score += 1

  // 包含特殊字符
  if (/[!@#$%^&*(),.?":{}|<>]/.test(password)) score += 1

  if (score <= 2) return 'weak'
  if (score <= 4) return 'medium'
  return 'strong'
}

export default {
  maskPhone,
  maskIdCard,
  maskEmail,
  maskName,
  maskBankCard,
  maskAddress,
  maskString,
  maskAmount,
  maskIP,
  checkPasswordStrength,
}
