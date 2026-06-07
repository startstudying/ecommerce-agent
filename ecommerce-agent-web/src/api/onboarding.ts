import request from '@/utils/request'

/**
 * 获取引导进度
 */
export function getOnboardingProgress() {
  return request.get('/merchant/onboarding')
}

/**
 * 完成引导步骤
 */
export function completeOnboardingStep(stepKey: string) {
  return request.post(`/merchant/onboarding/${stepKey}/complete`)
}

export default {
  getOnboardingProgress,
  completeOnboardingStep,
}
