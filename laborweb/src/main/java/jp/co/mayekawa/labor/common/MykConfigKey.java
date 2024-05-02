package jp.co.mayekawa.labor.common;

/**
 * 設定テーブルのキー。
 */
public final class MykConfigKey {

	/** 取込月切替日 */
	public static final String END_OF_CLOSING = "K001";

	/** 労務費集計ファイル配置ルートディレクトリ */
	public static final String FILE_ROOT_PATH = "K002";

	/** スキップ対象ディレクトリ */
	public static final String SKIP_DIRS = "K003";

	/** 労務費出力のCSV出力（{0}=対象年月、{1}=実行年月日時分秒） */
	public static final String RUMSYU_CSV_FILE = "K004";

	/** バックアップディレクトリ先ディレクトリ */
	public static final String BACKUP_DIR = "K005";

	/** 過去対象期間 */
	public static final String PAST_TERM = "K006";

	/** バッチ実行結果明細ファイル */
	public static final String DTL_EXCEL_FILE = "K007";

	/** 労務費集計表取込明細テンプレートエクセルファイル */
	public static final String TEMPLATE_EXCEL_FILE = "K008";

	/** CSVダウンロードラベル */
	public static final String CSV_DOWNLOAD_LABEL = "K009";

	/** 表示ページ数 */
	public static final String DISP_PAGE_SIZE = "K010";
}
