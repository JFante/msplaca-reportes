package imss.msplaca.reportes;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableFeignClients
@MapperScan("imss.msplaca.reportes.repository")
public class MsplacaReportesApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsplacaReportesApplication.class, args);
	}

}
