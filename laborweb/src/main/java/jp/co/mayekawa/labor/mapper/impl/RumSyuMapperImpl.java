package jp.co.mayekawa.labor.mapper.impl;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.RowBounds;

import jp.co.mayekawa.labor.model.labor.LaborCsvData;
import jp.co.mayekawa.labor.model.labor.RumSyu;

/**
 * 労務費集計表Mapperインターフェース。
 */
public interface RumSyuMapperImpl {

	/**
	 * CSV出力データ検索処理。
	 * 
	 * @param kkiym 会計年度
	 * @return CSV出力データ
	 */
	List<LaborCsvData> selectCsvData(String kkiym);

	/**
	 * CSV出力データ件数取得処理。
	 * 
	 * @param kkiym 会計年度
	 * @return 件数
	 */
	long countCsvData(String kkiym);

	/**
	 * エクセル情報登録処理。
	 * 
	 * @param rumSyu 労務費集計表
	 */
	void insertExcelData(RumSyu rumSyu);

	/**
	 * 削除処理。
	 * 
	 * @param rumSyu 労務費集計表
	 * @return 削除件数
	 */
	int delete(Map<String, Object> rumSyu);

	/**
	 * 検索処理。
	 * 
	 * @param rumSyu 検索条件
	 * @return 検索結果
	 */
	List<RumSyu> select(RumSyu rumSyu);

	/**
	 * 検索処理。
	 * 
	 * @param rumSyu 検索条件
	 * @param rowBounds RowBounds
	 * @return 検索結果
	 */
	List<RumSyu> select(RumSyu rumSyu, RowBounds rowBounds);

	/**
	 * 件数取得処理。
	 * 
	 * @param rumSyu 検索条件
	 * @return 件数
	 */
	long count(RumSyu rumSyu);
}
