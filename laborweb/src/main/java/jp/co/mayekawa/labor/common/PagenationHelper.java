/**
 * 
 */
package jp.co.mayekawa.labor.common;

import lombok.Data;

@Data
public class PagenationHelper {

	/**
	 * ページ番号。
	 */
	private int number;

	/**
	 * 一ページあたりの件数。
	 */
	private int size;

	/**
	 * 総ページ数。
	 */
	private int totalPages;

	/**
	 * 表示ページ数。
	 */
	private int dispPageSize;

	/**
	 * 最初のページ番号
	 */
	private int firstPageNumber;

	/**
	 * 最終ページ番号
	 */
	private int lastPageNumber;

	/**
	 * コンストラクタ。
	 * 
	 * @param number ページ番号
	 * @param size 一ページあたりの件数
	 * @param totalPages トータルページ数
	 * @param dispPageSize 表示ページ数
	 */
	public PagenationHelper(int number, int size, int totalPages, int dispPageSize) {
		this.number = number;
		this.size = size;
		this.totalPages = totalPages;
		this.dispPageSize = dispPageSize;

		// 表示すべき最終ページ番号を設定する
		if (totalPages <= dispPageSize) {
			// 総ページ数 ≦ 表示ページ数の場合は、総ページ数を設定する
			this.firstPageNumber = 0;
			this.lastPageNumber = totalPages;
		} else {
			int pageTerm = dispPageSize / 2;
			if (this.number < pageTerm + 1) {
				this.firstPageNumber = 0;
				this.lastPageNumber = dispPageSize;
			} else if (this.totalPages - pageTerm - 1 <= this.number) {
				this.firstPageNumber = totalPages - dispPageSize;
				this.lastPageNumber = totalPages;
			} else {
				this.firstPageNumber = this.number - pageTerm;
				this.lastPageNumber = this.number + pageTerm + 1;
			}
		}
	}

	/**
	 * 前ページ存在フラグ。
	 * 
	 * @return 存在する場合はtrue、そうでなければfalse
	 */
	public boolean hasPrevious() {
		return this.number > 0;
	}

	/**
	 * 後ページ存在フラグ。
	 * 
	 * @return 存在する場合はtrue、そうでなければfalse
	 */
	public boolean hasNext() {
		return this.number != (this.totalPages - 1);
	}
}
