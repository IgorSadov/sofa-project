package sadovskiy.bet.sofiabet;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import sadovskiy.bet.sofiabet.service.LivePoller;

@SpringBootTest
@RunWith(SpringRunner.class)
@ActiveProfiles("dev")
class SofiaBetApplicationTests {

    @Autowired
    private LivePoller livePoller;
    @Test
    void contextLoads() {

        livePoller.poll();

    }

}
