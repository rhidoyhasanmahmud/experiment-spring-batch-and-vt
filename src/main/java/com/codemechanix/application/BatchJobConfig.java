package com.codemechanix.application;

import com.codemechanix.application.Person;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableBatchProcessing
public class BatchJobConfig {

	// 👇 Reader (read from SOURCE_TABLE)
	@Bean
	public JdbcCursorItemReader<Person> reader(DataSource dataSource) {
		JdbcCursorItemReader<Person> reader = new JdbcCursorItemReader<>();
		reader.setDataSource(dataSource);
		reader.setSql("SELECT ID, NAME FROM SOURCE_TABLE");
		reader.setRowMapper(new BeanPropertyRowMapper<>(Person.class));
		return reader;
	}

	// 👇 Processor (transform data)
	@Bean
	public ItemProcessor<Person, Person> processor() {
		return person -> {
			person.setName(person.getName().toUpperCase()); // Example transform
			return person;
		};
	}

	// 👇 Writer (write into TARGET_TABLE)
	@Bean
	public JdbcBatchItemWriter<Person> writer(DataSource dataSource) {
		JdbcBatchItemWriter<Person> writer = new JdbcBatchItemWriter<>();
		writer.setItemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>());
		writer.setSql("INSERT INTO TARGET_TABLE (ID, NAME) VALUES (:id, :name)");
		writer.setDataSource(dataSource);
		return writer;
	}

	// 👇 Step
	@Bean
	public Step demoStep(JobRepository jobRepository,
						 PlatformTransactionManager transactionManager,
						 JdbcCursorItemReader<Person> reader,
						 ItemProcessor<Person, Person> processor,
						 JdbcBatchItemWriter<Person> writer) {

		return new StepBuilder("demoStep", jobRepository)
				.<Person, Person>chunk(500, transactionManager) // process 500 rows per transaction
				.reader(reader)
				.processor(processor)
				.writer(writer)
				.build();
	}

	// 👇 Job
	@Bean
	public Job demoJob(JobRepository jobRepository, Step demoStep) {
		return new JobBuilder("demoJob", jobRepository)
				.start(demoStep)
				.build();
	}
}
