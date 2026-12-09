package esprit.canditature;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "esprit.canditature.feignClient")
public class CanditatureApplication {

	public static void main(String[] args) {
		SpringApplication.run(
				CanditatureApplication.class, args
		);
	}
}