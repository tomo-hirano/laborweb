package jp.co.mayekawa.labor.exception;

import java.io.File;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * アプリケーション例外。
 */
public class LaborException extends Exception {

	private static final long serialVersionUID = 9158135609922656949L;

	/**
	 * ロガー
	 */
	private static final Logger logger = LoggerFactory.getLogger(LaborException.class.getName());

	/**
	 * コンストラクタ。
	 * 
	 * @param message メッセージ
	 */
	public LaborException(String message) {
		super(message);
		logger.error(message);
	}

	/**
	 * コンストラクタ。
	 * 
	 * @param message メッセージ
	 * @param file 対象ファイル
	 */
	public LaborException(String message, File file) {
		super(message);
		logger.error(message + "　対象ファイル：{}", file.getName());
	}
}
