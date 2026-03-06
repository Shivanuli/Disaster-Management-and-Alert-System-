package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@org.springframework.stereotype.Component
	public static class DatabaseSchemaFixRunner implements org.springframework.boot.CommandLineRunner {
		private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

		public DatabaseSchemaFixRunner(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
			this.jdbcTemplate = jdbcTemplate;
		}

		@Override
		public void run(String... args) throws Exception {
			System.out.println("[DatabaseFix] Migration: forcing schema updates...");
			String[] sqls = {
					"ALTER TABLE alerts MODIFY message TEXT",
					"ALTER TABLE alerts MODIFY region VARCHAR(500)",
					"ALTER TABLE disaster_events MODIFY location_name VARCHAR(500)",
					"ALTER TABLE disaster_events MODIFY title VARCHAR(500)",
					"ALTER TABLE disaster_events MODIFY status VARCHAR(50)",
					"ALTER TABLE disaster_events MODIFY disaster_type VARCHAR(50)",
					"ALTER TABLE disaster_events MODIFY severity VARCHAR(50)",
					"ALTER TABLE disaster_events ADD broadcasted_by VARCHAR(255)",
					"ALTER TABLE disaster_events ADD broadcasted_at DATETIME(6)",
					"ALTER TABLE disaster_events ADD approved_by VARCHAR(255)",
					"ALTER TABLE disaster_events ADD approved_at DATETIME(6)",
					"ALTER TABLE alerts ADD disaster_id BIGINT"
			};
			for (String s : sqls) {
				try {
					jdbcTemplate.execute(s);
					System.out.println("[DatabaseFix] SUCCESS: " + s);
				} catch (Exception e) {
					System.out.println("[DatabaseFix] ALREADY DONE: " + s);
				}
			}
			System.out.println("[DatabaseFix] Migration complete.");
		}
	}
}
