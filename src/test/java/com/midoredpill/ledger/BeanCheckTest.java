package com.midoredpill.ledger;

import com.midoredpill.ledger.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class BeanCheckTest {
    @Autowired
    ApplicationContext ac;

    @Test
    void SingletonTest(){
        ExpenseService service1 = ac.getBean(ExpenseService.class);
        ExpenseService service2 = ac.getBean(ExpenseService.class);

        assertThat(service1).isSameAs(service2);
    }
}
