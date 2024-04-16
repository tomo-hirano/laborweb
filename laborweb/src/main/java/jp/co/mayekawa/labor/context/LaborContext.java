package jp.co.mayekawa.labor.context;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * Context（労務費集計表）。労務費集計表を読み込むための設定値を集めたコンテキストです。
 */
@ConfigurationProperties(prefix = "labor.excel")
@PropertySource(value = "classpath:labor-excel.properties")
@Data
@Component
public class LaborContext {

	/** エクセルのシート数 */
	private int sheetCount;

	/** 1ページあたりの行数 */
	private int rowsPerPage;

	/** 業務情報開始行 */
	private int startRowNo;

	/** 業務情報開始列 */
	private int startColNo;

	/** 1プロジェクト毎のセルカウント */
	private int rowsPerProj;

	/** 作業区分1のセルカウント（横軸のみ） */
	private int rowsPerSgyotyp1;

	/** インデックス */
	private final Index index = new Index();

	/**
	 * インデックス。
	 */
	@Data
	public static class Index {
		/** 月列番号 */
		private int month;

		/** 日列番号 */
		private int day;

		/** 列 */
		private final Row row = new Row();

		/** 行 */
		private final Col col = new Col();

		/**
		 * 列。
		 */
		@Data
		public static class Row {
			/** 社員番号 */
			private int empNo;

			/** 会計年度 */
			private int fiscalYm;

			/** ファイル名 */
			private int fileName;

		}

		/**
		 * 行。
		 */
		@Data
		public static class Col {
			/** 社員番号 */
			private int empNo;

			/** 会計年度 */
			private int fiscalYm;

			/** ファイル名 */
			private int fileName;

		}
	}
}
