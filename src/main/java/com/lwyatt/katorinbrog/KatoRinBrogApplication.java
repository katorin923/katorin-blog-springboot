package com.lwyatt.katorinbrog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//扫描和mapper扫描，mapper扫描后，可以将mapper注入到service中使用
@SpringBootApplication(scanBasePackages = "com.lwyatt")
@MapperScan("com.lwyatt.repository.mapper")
public class KatoRinBrogApplication {

	public static void main(String[] args) {
		SpringApplication.run(KatoRinBrogApplication.class, args);
	}

}
