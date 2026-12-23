package ma.uir.awd.bonus;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
@SpringBootApplication
@EntityScan("ma.uir.awd.model")
public class BonusApplication {public static void main(String[] args){SpringApplication.run(BonusApplication.class,args);}}
