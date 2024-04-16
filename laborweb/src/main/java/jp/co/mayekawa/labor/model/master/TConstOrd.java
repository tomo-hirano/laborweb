package jp.co.mayekawa.labor.model.master;

import java.util.ArrayList;
import java.util.Collection;

import org.apache.commons.lang3.StringUtils;

import lombok.Data;

/**
 * 工事受注データVIEW
 */
@Data
public class TConstOrd {

	/**
	 * プロジェクト番号
	 */
	private String o7ConstordPrjctno;

	/**
	 * 直間区分
	 */
	private String o7ConstordTykntyp;

	/**
	 * 受注番号
	 */
	private String o7ConstordJcuno;

	/**
	 * 受注行番号
	 */
	private int o7ConstordJcugyono;

	/**
	 * 売上部門コード
	 */
	private String o7ConstordUrgbmncd;

	/**
	 * プロジェクト区分取得処理。
	 * 
	 * @return 直間区分 = 通常の場合、"0"、そうでなければ"1"
	 */
	public String getPrjcttyp() {
		return "通常".equals(this.o7ConstordTykntyp) ? "0" : "1";
	}

	/**
	 * キー項目取得。
	 * 
	 * @return ユニーク情報となる項目の組み合わせ
	 */
	public String getKojJcuDataKey() {
		Collection<String> keys = new ArrayList<String>();
		keys.add(o7ConstordPrjctno);
		// OBIC7ではNULL値が存在するが、ローカルコピーは NULL -> 空に強制変換されているため、NULL値の考慮はしない
		keys.add(o7ConstordJcuno);
		// OBIC7ではNULL値が存在するが、ローカルコピーは NULL -> 0 に強制変換されているため、0値の考慮を行う
		keys.add(o7ConstordJcugyono == 0 ? StringUtils.EMPTY : String.valueOf(o7ConstordJcugyono));
		return String.join("^", keys);
	}
}
