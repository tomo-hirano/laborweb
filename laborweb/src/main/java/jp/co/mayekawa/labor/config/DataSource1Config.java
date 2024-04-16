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
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * データソース（DB = labor）
 */
@Configuration
@MapperScan(basePackages = { "jp.co.mayekawa.labor.mapper.labor" }, sqlSessionFactoryRef = "sqlSessionFactory1")
public class DataSource1Config {

	@Bean(name = { "datasource1Properties" })
	@Primary
	@ConfigurationProperties(prefix = "spring.datasource1")
	public DataSourceProperties datasource1Properties() {
		return new DataSourceProperties();
	}

	@Bean(name = { "datasource1" })
	@Primary
	public DataSource datasource1(@Qualifier("datasource1Properties") DataSourceProperties properties) {
		return properties.initializeDataSourceBuilder().build();
	}

	@Bean(name = { "txManager1" })
	@Primary
	public PlatformTransactionManager txManager1(@Qualifier("datasource1") DataSource dataSource1) {
		return new DataSourceTransactionManager(dataSource1);
	}

	@Bean(name = { "sqlSessionFactory1" })
	@Primary
	public SqlSessionFactory sqlSessionFactory(@Qualifier("datasource1") DataSource datasource1) throws Exception {
		SqlSessionFactoryBean sqlSessionFactory = new SqlSessionFactoryBean();
		sqlSessionFactory.setDataSource(datasource1);
		// mybatis.configuration.map-underscore-to-camel-case=true で有効にならないので設定する
		SqlSessionFactory factory = sqlSessionFactory.getObject();
		factory.getConfiguration().setMapUnderscoreToCamelCase(true);
		return factory;
	}
}
