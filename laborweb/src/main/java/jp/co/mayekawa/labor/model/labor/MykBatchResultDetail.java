package jp.co.mayekawa.labor.model.labor;

import lombok.Data;

/**
 * バッチ結果明細
 */
@Data
public class MykBatchResultDetail {

	/**
	 * 
	 */
	public static int TYPE_INFO = 0;

	/**
	 * 
	 */
	public static int TYPE_WARN = 1;

	/**
	 * 
	 */
	public static int TYPE_ERROR = 9;

	/**
	 * 明細ID
	 */
	public long resultDetailId;

	/**
	 * Job実行ID
	 */
	public long jobExecutionId;

	/**
	 * ファイルパス
	 */
	public String filePath;

	/**
	 * ファイル名
	 */
	public String fileName;

    /**
     * 担当者コード
     */
    private String tanCd;

	/**
	 * データ件数
	 */
	public int dataCount;

	/**
	 * メッセージタイプ
	 */
	public int messageType;

	/**
	 * メッセージ
	 */
	public String message;
}
