package jp.co.mayekawa.labor.common;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * ユーティリティクラス。
 */
@Component
public class CommonUtils {

	/**
	 * ディレクトリ一覧取得処理。
	 * 
	 * @param root 対象ルートディレクトリ
	 * @return ディレクトリ一覧
	 * @throws IOException ディレクトリ一覧取得時
	 */
	public static List<Path> getDirList(Path path, String skipDir) throws IOException {

		List<Path> targetDirs = new ArrayList<>();
		// パスを取得
		String[] skipDirs = StringUtils.split(skipDir, "^");
		Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
			@Override
			public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
				for (String skipDir : skipDirs) {
					if (Path.of(skipDir).endsWith(dir.getFileName())) {
						// バックアップディレクトリだったら、それ以降は無視する。
						return FileVisitResult.SKIP_SUBTREE;
					}
				}
				targetDirs.add(dir);
				return FileVisitResult.CONTINUE;
			}
		});
		return targetDirs;
	}

	/**
	 * 「全角数字」を「半角数字」へ変換処理を実施する。
	 *
	 * @param s 対象文字列
	 * @return 変換結果
	 */
	public static String toHalfWidth(String s) {
		StringBuilder sb = new StringBuilder(s);
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (0xFF10 <= c && c <= 0xFF19) {
				sb.setCharAt(i, (char) (c - 0xFEE0));
			}
		}
		return sb.toString();
	}

	/**
	 * 文字列数値判定処理。
	 * 
	 * @param str 文字列
	 * @return 数値だけの場合true、そうでなければfalse。
	 */
	public static boolean isNumeric(String str) {
		return str != null && str.matches("[-+]?\\d*\\.?\\d+");
	}

}
