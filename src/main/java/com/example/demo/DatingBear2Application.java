package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @file DatingBear2Application.java
 * @brief Spring Boot 交友配對應用程式的主要啟動類別
 * 
 * 這個類別是整個應用程式的入口點，負責啟動 Spring Boot 應用程式。
 * 使用 @SpringBootApplication 註解來啟用自動配置、組件掃描和配置。
 */
@SpringBootApplication
public class DatingBear2Application {

	/**
	 * @brief 應用程式主要入口點
	 * @param args 命令列參數
	 * 
	 * 啟動 Spring Boot 應用程式，初始化所有必要的組件和服務。
	 */
	public static void main(String[] args) {
		SpringApplication.run(DatingBear2Application.class, args);
	}

}
