package jp.co.mayekawa.labor.config;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * データソース（DB = obic7_mstview）
 */
@Configuration
@MapperScan(basePackages = { "jp.co.mayekawa.labor.mapper.master" }, sqlSessionFactoryRef = "sqlSessionFactory2")
public class DataSource2Config {

	@Bean(name = { "datasource2Properties" })
	@ConfigurationProperties(prefix = "spring.datasource2")
	public DataSourceProperties datasource2Properties() {
		return new DataSourceProperties();
	}

	@Bean(name = { "datasource2" })
	public DataSource datasource2(@Qualifier("datasource2Properties") DataSourceProperties properties) {
		return properties.initializeDataSourceBuilder().build();
	}

	@Bean(name = { "txManager2" })
	public PlatformTransactionManager txManager2(@Qualifier("datasource2") DataSource dataSource2) {
		return new DataSourceTransactionManager(dataSource2);
	}

	@Bean(name = { "sqlSessionFactory2" })
	public SqlSessionFactory sqlSessionFactory(@Qualifier("datasource2") DataSource datasource2) throws Exception {
		SqlSessionFactoryBean sqlSessionFactory = new SqlSessionFactoryBean();
		sqlSessionFactory.setDataSource(datasource2);
		// mybatis.configuration.map-underscore-to-camel-case=true で有効にならないので設定する
		SqlSessionFactory factory = sqlSessionFactory.getObject();
		factory.getConfiguration().setMapUnderscoreToCamelCase(true);
		return factory;
	}
}