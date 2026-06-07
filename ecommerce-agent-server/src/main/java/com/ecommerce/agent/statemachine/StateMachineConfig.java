package com.ecommerce.agent.statemachine;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 状态机配置 - 注册各领域状态机 Bean
 */
@Configuration
public class StateMachineConfig {

    @Bean
    public OrderStateMachine orderStateMachine() {
        return new OrderStateMachine();
    }

    @Bean
    public PaymentStateMachine paymentStateMachine() {
        return new PaymentStateMachine();
    }

    @Bean
    public AfterSaleStateMachine afterSaleStateMachine() {
        return new AfterSaleStateMachine();
    }
}
