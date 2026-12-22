package ifpr.edu.br.mooc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MoocApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoocApplication.class, args);
	}

}
