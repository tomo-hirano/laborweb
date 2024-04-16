package jp.co.mayekawa.labor.exception;

import java.io.File;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * プロジェクト間違い例外。
 */
public class IncorrProjectException extends Exception {

	private static final long serialVersionUID = -7393298390655206438L;

	/**
	 * ロガー
	 */
	private static final Logger logger = LoggerFactory.getLogger(LaborException.class.getName());

	/**
	 * コンストラクタ。
	 * 
	 * @param message メッセージ
	 */
	public IncorrProjectException(String message) {
		super(message);
		logger.error(message);
	}

	/**
	 * コンストラクタ。
	 * 
	 * @param message メッセージ
	 * @param file 対象ファイル
	 */
	public IncorrProjectException(String message, File file) {
		super(message);
		logger.error(message + "　対象ファイル：{}", file.getName());
	}
}