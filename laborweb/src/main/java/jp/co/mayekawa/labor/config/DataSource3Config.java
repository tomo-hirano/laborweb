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
 * データソース（DB = labor_ri）
 */
@Configuration
@MapperScan(basePackages = { "jp.co.mayekawa.labor.mapper.mykri" }, sqlSessionFactoryRef = "sqlSessionFactory3")
public class DataSource3Config {

	@Bean(name = { "datasource3Properties" })
	@ConfigurationProperties(prefix = "spring.datasource3")
	public DataSourceProperties datasource3Properties() {
		return new DataSourceProperties();
	}

	@Bean(name = { "datasource3" })
	public DataSource datasource3(@Qualifier("datasource3Properties") DataSourceProperties properties) {
		return properties.initializeDataSourceBuilder().build();
	}

	@Bean(name = { "txManager3" })
	public PlatformTransactionManager txManager3(@Qualifier("datasource3") DataSource dataSource3) {
		return new DataSourceTransactionManager(dataSource3);
	}

	@Bean(name = { "sqlSessionFactory3" })
	public SqlSessionFactory sqlSessionFactory(@Qualifier("datasource3") DataSource datasource3) throws Exception {
		SqlSessionFactoryBean sqlSessionFactory = new SqlSessionFactoryBean();
		sqlSessionFactory.setDataSource(datasource3);
		// mybatis.configuration.map-underscore-to-camel-case=true で有効にならないので設定する
		SqlSessionFactory factory = sqlSessionFactory.getObject();
		factory.getConfiguration().setMapUnderscoreToCamelCase(true);
		return factory;
	}
}