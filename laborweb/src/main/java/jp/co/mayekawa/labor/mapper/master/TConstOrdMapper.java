package jp.co.mayekawa.labor.mapper.master;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.model.master.TConstOrd;

/**
 * 工事受注データVIEWMapper
 */
@Transactional(transactionManager = "txManager2")
@Mapper
public interface TConstOrdMapper {

	/**
	 * 検索処理。
	 * 
	 * @return 検索結果
	 */
	List<TConstOrd> select();
}
