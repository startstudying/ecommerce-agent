package com.ecommerce.agent.skill.handler;

import com.ecommerce.agent.skill.service.SkillRegistryService;
import org.springframework.stereotype.Component;

@Component
public class SkillHandlerInitializer {

    public SkillHandlerInitializer(SkillRegistryService registryService,
                                   ProductTitleSkillHandler productTitleSkillHandler,
                                   ProductDetailSkillHandler productDetailSkillHandler,
                                   CustomerServiceReplySkillHandler customerServiceReplySkillHandler,
                                   AfterSaleReviewSkillHandler afterSaleReviewSkillHandler,
                                   OrderRiskAnalysisSkillHandler orderRiskAnalysisSkillHandler,
                                   NegativeReviewReplySkillHandler negativeReviewReplySkillHandler,
                                   MarketingCopySkillHandler marketingCopySkillHandler,
                                   SessionSummarySkillHandler sessionSummarySkillHandler) {
        registryService.registerHandler(productTitleSkillHandler);
        registryService.registerHandler(productDetailSkillHandler);
        registryService.registerHandler(customerServiceReplySkillHandler);
        registryService.registerHandler(afterSaleReviewSkillHandler);
        registryService.registerHandler(orderRiskAnalysisSkillHandler);
        registryService.registerHandler(negativeReviewReplySkillHandler);
        registryService.registerHandler(marketingCopySkillHandler);
        registryService.registerHandler(sessionSummarySkillHandler);
    }
}
