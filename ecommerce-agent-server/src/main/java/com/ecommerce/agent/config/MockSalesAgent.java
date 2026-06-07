package com.ecommerce.agent.config;

import com.ecommerce.agent.agent.SalesAgent;
import lombok.extern.slf4j.Slf4j;

/**
 * Mock SalesAgent 实现
 * 当没有配置 OPENAI_API_KEY 时使用，提供基础的回复功能
 */
@Slf4j
public class MockSalesAgent implements SalesAgent {

    @Override
    public String chat(String message) {
        log.debug("MockSalesAgent chat: {}", message);

        String lowerMsg = message.toLowerCase();

        // 简单的关键词匹配回复
        if (lowerMsg.contains("订单") || lowerMsg.contains("下单")) {
            return "我可以帮您创建订单草稿。请先选择商品，然后我会帮您生成订单并计算价格。您确认后，我才会提交正式订单。\n\n" +
                   "【提示】当前使用的是 Mock 模式，AI 功能需要配置 OPENAI_API_KEY 才能正常使用。";
        }
        if (lowerMsg.contains("商品") || lowerMsg.contains("产品")) {
            return "我可以帮您搜索商品、查看商品详情。请告诉我您想找什么类型的商品？\n\n" +
                   "【提示】当前使用的是 Mock 模式，AI 功能需要配置 OPENAI_API_KEY 才能正常使用。";
        }
        if (lowerMsg.contains("支付") || lowerMsg.contains("付款")) {
            return "在您确认订单后，我会生成支付链接。您需要自行完成支付，我不会自动扣款。\n\n" +
                   "【提示】当前使用的是 Mock 模式，AI 功能需要配置 OPENAI_API_KEY 才能正常使用。";
        }
        if (lowerMsg.contains("物流") || lowerMsg.contains("快递")) {
            return "我可以帮您查询订单的物流信息。请提供订单号，我来帮您查看。\n\n" +
                   "【提示】当前使用的是 Mock 模式，AI 功能需要配置 OPENAI_API_KEY 才能正常使用。";
        }
        if (lowerMsg.contains("退款") || lowerMsg.contains("售后")) {
            return "我可以帮您处理售后申请。请告诉我订单号和退款原因，我来协助您。\n\n" +
                   "【提示】当前使用的是 Mock 模式，AI 功能需要配置 OPENAI_API_KEY 才能正常使用。";
        }
        if (lowerMsg.contains("退货") || lowerMsg.contains("退款") || lowerMsg.contains("售后")
                || lowerMsg.contains("政策") || lowerMsg.contains("规则") || lowerMsg.contains("发货")
                || lowerMsg.contains("多久") || lowerMsg.contains("几天") || lowerMsg.contains("支持")
                || lowerMsg.contains("可以吗") || lowerMsg.contains("说明") || lowerMsg.contains("保养")
                || lowerMsg.contains("保修") || lowerMsg.contains("faq") || lowerMsg.contains("问题")) {
            return "关于您询问的店铺政策/售后/规则问题，我需要查询知识库来为您提供准确的答案。\n\n"
                 + "【提示】当前使用的是 Mock 模式。配置 OPENAI_API_KEY 后，Agent 会自动调用知识库工具检索相关文档并回答。";
        }

        return "我是您的AI购物助手，可以帮您：\n" +
               "1. 搜索和推荐商品\n" +
               "2. 创建和管理订单\n" +
               "3. 查询物流信息\n" +
               "4. 处理售后问题\n\n" +
               "【提示】当前使用的是 Mock 模式，AI 功能需要配置 OPENAI_API_KEY 才能正常使用。";
    }

    @Override
    public String recommendProducts(String userNeeds) {
        log.debug("MockSalesAgent recommendProducts: {}", userNeeds);
        return "根据您的需求，我为您推荐以下商品：\n\n" +
               "1. Apple iPhone 15 Pro - 高性能智能手机\n" +
               "2. 雅诗兰黛小棕瓶 - 护肤精华\n" +
               "3. 三只松鼠坚果礼盒 - 休闲零食\n\n" +
               "【提示】当前使用的是 Mock 模式，完整的智能推荐需要配置 OPENAI_API_KEY。";
    }

    @Override
    public String answerProductQuestion(String productName, String question) {
        log.debug("MockSalesAgent answerProductQuestion: product={}, question={}", productName, question);
        return "关于【" + productName + "】的问题：" + question + "\n\n" +
               "这是一个示例回复。详细的商品问答需要配置 OPENAI_API_KEY 才能使用 AI 功能。\n\n" +
               "【提示】当前使用的是 Mock 模式。";
    }
}
