package jp.co.mayekawa.labor.mapper.impl;

import java.util.Collection;

import jp.co.mayekawa.labor.model.labor.MykConfig;

/**
 * 設定Mapperインターフェース。
 */
public interface ConfigMapperImpl {

	/**
	 * 一件取得処理。
	 * 
	 * @param configKey 設定キー
	 * @return 設定
	 */
	MykConfig selectOne(String configKey);

	/**
	 * 検索処理。
	 * 
	 * @param configKeys 設定キー群
	 * @return 検索結果
	 */
	Collection<MykConfig> select(Collection<String> configKeys);

	/**
	 * 更新処理。
	 * 
	 * @param map 更新条件
	 * @return 更新件数
	 */
	int updateConfigValue(MykConfig mykConfig);
}
