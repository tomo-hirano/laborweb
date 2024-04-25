package jp.co.mayekawa.labor.model.labor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

import lombok.Data;

/**
 * 労務集計モデル。
 */
@Data
public class RumSyu  {
	/**
	 * 会計年月
	 */
	private String kkiym;
	/**
	 * 表示用会計年月
	 */
	private String dispKkiym;
	/**
	 * 担当者コード
	 */
	private String tancd;
	/**
	 * 作業日
	 */
	private String sgyodate;
	/**
	 * 項番
	 */
	private int colno;
	/**
	 * 日報分類区分
	 */
	private String nipbrityp;
	/**
	 * プロジェクト区分
	 */
	private String prjcttyp;
	/**
	 * プロジェクト番号
	 */
	private String prjctno;
	/**
	 * 受注番号
	 */
	private String jcuno;
	/**
	 * 受注行番号
	 */
	private String jcugyono;
	/**
	 * 費用負担部門コード
	 */
	private String hiyoftnbmncd;
	/**
	 * 作業区分1
	 */
	private String sgyotyp1;
	/**
	 * 作業区分2
	 */
	private String sgyotyp2;
	/**
	 * 作業区分3
	 */
	private String sgyotyp3;
	/**
	 * 作業時間
	 */
	private double sgyotime;
	/**
	 * 備考
	 */
	private String note;
	/**
	 * Job実行ID
	 */
	private long jobExecutionId;
	/**
	 * 登録日時
	 */
	private LocalDateTime trkdtm;
	/**
	 * 登録ユーザID
	 */
	private String trkusrid;
	/**
	 * 更新日時
	 */
	private LocalDateTime upddtm;
	/**
	 * 更新ユーザID
	 */
	private String updusrid;

	/**
	 * キー項目取得。
	 * @return ユニーク情報となる項目の組み合わせ
	 */
	public String getKeyCode() {
		Collection<String> keys = new ArrayList<String>();
		keys.add(kkiym);
		keys.add(tancd);
		keys.add(sgyodate);
		keys.add(String.valueOf(colno));
		keys.add(prjctno);
		keys.add(jcuno);
		keys.add(jcugyono);
		keys.add(sgyotyp1);
		keys.add(sgyotyp2);
		return String.join("^", keys);
	}

	/**
	 * キー項目取得。
	 * @return ユニーク情報となる項目の組み合わせ
	 */
	public String getKojJcuDataKey() {
		Collection<String> keys = new ArrayList<String>();
		keys.add(prjctno);
		keys.add(jcuno);
		keys.add(jcugyono);
		return String.join("^", keys);
	}
}
