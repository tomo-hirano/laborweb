package jp.co.mayekawa.labor.base;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.beans.factory.annotation.Autowired;

import jp.co.mayekawa.labor.common.CommonUtils;
import jp.co.mayekawa.labor.common.MykConfigKey;
import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.ConfigMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;
import jp.co.mayekawa.labor.model.labor.LaborCsvData;
import jp.co.mayekawa.labor.model.labor.MykBatchResult;
import jp.co.mayekawa.labor.model.labor.MykBatchResultDetail;
import jp.co.mayekawa.labor.model.labor.RumSyu;

/**
 * 既定Service。
 */
public abstract class BaseLaborService {

	/**
	 * ユーティリティクラス。
	 */
	@Autowired
	CommonUtils commonUtils;

	/**
	 * バッチ結果詳細Mapper取得処理。
	 * 
	 * @return バッチ結果詳細Mapper
	 */
	protected abstract BatchResultDetailMapperImpl getBatchResultDetailMapper();

	/**
	 * バッチ結果Mapper取得処理。
	 * 
	 * @return バッチ結果Mapper
	 */
	protected abstract BatchResultMapperImpl getBatchResultMapper();

	/**
	 * 労務費集計Mapper取得処理。
	 * 
	 * @return 労務費集計Mapper
	 */
	protected abstract RumSyuMapperImpl getRumSyuMapper();

	/**
	 * 設定Mapper取得処理。
	 * 
	 * @return 設定Mapper
	 */
	protected abstract ConfigMapperImpl getConfigMapper();

	/**
	 * バッチ結果取得処理。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @return バッチ結果
	 */
	public MykBatchResult getBatchResult(Long jobExecutionId) {
		return getBatchResultMapper().selectOne(jobExecutionId);
	}

	/**
	 * 実行結果取得処理。
	 * 
	 * @param param 入力パラメータ
	 * @return 実行結果
	 */
	public List<MykBatchResult> getResultData(Map<String, ?> param) {

		List<MykBatchResult> resultList = getBatchResultMapper().select(param);

		// 英文字のため、日本語文字にマッピングする
		for (MykBatchResult mykBatchResult : resultList) {
			// ステータス
			if (StringUtils.equals(BatchStatus.COMPLETED.name(), mykBatchResult.getStatus())) {
				mykBatchResult.setDispStatus("○");
			} else {
				mykBatchResult.setDispStatus("×");
			}

			// 終了コード
			if (StringUtils.equals(ExitStatus.COMPLETED.getExitCode(), mykBatchResult.getExitCode())) {
				mykBatchResult.setDispExitCode("○");
			} else {
				mykBatchResult.setDispExitCode("×");
			}

			// 会計年度
			String kkiym = mykBatchResult.getKkiym();
			mykBatchResult.setDispKkiym(
					String.format("%s/%s", StringUtils.substring(kkiym, 2, 4), StringUtils.substring(kkiym, 4, 6)));

		}
		return resultList;
	}

	/**
	 * 実行明細取得処理。
	 * 
	 * @param jobExecutionId JOB実行ID
	 * @return 実行明細データ
	 */
	public List<MykBatchResultDetail> getResultDetailData(Long jobExecutionId) {

		// パスを取得
		Path path = Paths.get(getConfigValue(MykConfigKey.FILE_ROOT_PATH));

		List<MykBatchResultDetail> resultList = getBatchResultDetailMapper().select(jobExecutionId.longValue());
		for (MykBatchResultDetail mykBatchResultDetail : resultList) {
			// ファイルパスの一部を削除
			mykBatchResultDetail.setFilePath(StringUtils.remove(mykBatchResultDetail.getFilePath(), path.toString()));
		}

		return resultList;
	}

	/**
	 * CSVデータ取得処理。
	 * 
	 * @param kkiym 会計年月
	 * @return CSVデータ
	 */
	public List<LaborCsvData> getLaborCsvData(String kkiym) {
		List<LaborCsvData> csvDataList = getRumSyuMapper().selectCsvData(kkiym);
		csvDataList.stream().forEach((data) -> {
			// NULL値だと、CSV変換が正しく動かない。
			// そのため、NULL値が入る可能性のある項目は空文字へ変換する。
			data.setJcuno(StringUtils.defaultString(data.getJcuno()));
			data.setJcugyono(StringUtils.defaultString(data.getJcugyono()));
			data.setHiyoftnbmncd(StringUtils.defaultString(data.getHiyoftnbmncd()));
			data.setSgyotyp3(StringUtils.defaultString(data.getSgyotyp3()));
			// 数値型は正しく文字列が囲まれないので、文字列に変換する。
			// String型で取得すると、表示がおかしいので意図的に文字列変換処理を入れる。
			data.setCsvSgyotime(String.valueOf(data.getSgyotime()));
		});
		return csvDataList;
	}

	/**
	 * バッチ実行年月取得処理。
	 * 
	 * @return
	 */
	public Map<String, String> getBatchExecTerm() {

		DateTimeFormatter labelFormatter = DateTimeFormatter.ofPattern("yyyy年MM月");
		DateTimeFormatter keyFormatter = DateTimeFormatter.ofPattern("yyyyMM");

		int endOfClosing = Integer.parseInt(getConfigValue(MykConfigKey.END_OF_CLOSING));

		Map<String, String> map = new TreeMap<>(new Comparator<String>() {
			public int compare(String m, String n) {
				return m.compareTo(n) * -1;
			}
		});

		LocalDate now = LocalDate.now();
		boolean isBefore = now.getDayOfMonth() <= endOfClosing;
		if (isBefore) {
			// 取込月切替日より前の日付だった場合は、開始月を減らす
			now = now.minusMonths(1);
		}

		int pastTerm = Integer.parseInt(getConfigValue(MykConfigKey.PAST_TERM));
		for (int i = 0; i < pastTerm; i++) {
			LocalDate minusMonths = now.minusMonths(i);
			map.put(minusMonths.format(keyFormatter), minusMonths.format(labelFormatter));
		}

		return map;
	}

	/**
	 * バッチ実行ディレクトリ取得処理。
	 * 
	 * @return バッチ実行ディレクトリ一覧
	 * @throws IOException ディレクトリ一覧取得時
	 * @throws InterruptedException 
	 */
	public List<Map<String, String>> getExecDirs() throws IOException {

		List<Map<String, String>> ret = new ArrayList<>();

		Path path = Paths.get(getConfigValue(MykConfigKey.FILE_ROOT_PATH));
		String skipDir = getConfigValue(MykConfigKey.SKIP_DIRS);
		commonUtils.getDirList(path, skipDir).stream().forEach((data) -> {
			String value = StringUtils.remove(data.toString(), path.toString());
			Map<String, String> map = new HashMap<>();
			map.put("label", value);
			map.put("value", value);
			ret.add(map);
		});

		return ret;
	}

	/**
	 * 設定値取得。
	 * 
	 * @param key 設定キー
	 * @return 設定値
	 */
	public String getConfigValue(String key) {
		return getConfigMapper().selectOne(key).getConfigValue();
	}

	/**
	 * 検索処理。
	 * 
	 * @param rumsyu 労務集計
	 * @return 検索結果
	 */
	public List<RumSyu> getRumSyuData(RumSyu rumsyu) {

		List<RumSyu> resultList = this.getRumSyuMapper().select(rumsyu);
		resultList.stream().forEach(record -> {
			String kkiym = record.getKkiym();
			record.setDispKkiym(
					String.format("%s/%s", StringUtils.substring(kkiym, 2, 4), StringUtils.substring(kkiym, 4, 6)));
		});
		return resultList;
	}

	/**
	 * セル値設定処理。
	 * 
	 * @param row   Row
	 * @param idx   列番号
	 * @param value 設定値
	 */
	private void setCellValue(Row row, int idx, int value) {
		Cell cell = row.createCell(idx);
		cell.setCellValue(value);
	}

	/**
	 * セル値設定処理。
	 * 
	 * @param row   Row
	 * @param idx   列番号
	 * @param value 設定値
	 */
	private void setCellValue(Row row, int idx, String value) {
		Cell cell = row.createCell(idx);
		cell.setCellValue(value);
	}

	/**
	 * バッチ結果詳細Book作成処理。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @return バッチ結果詳細Book
	 */
	public XSSFWorkbook createResultDetailWorkbook(Long jobExecutionId) {
		// 対象となるログ情報を取得する
		List<MykBatchResultDetail> resultList = this.getResultDetailData(jobExecutionId);

		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet();
		// ヘッダを作成
		Row headerRow = sheet.createRow(0);
		String[] headerColumn = { "ファイルパス", "ファイル名", "処理結果", "処理件数" };
		for (int i = 0, n = headerColumn.length; i < n; i++) {
			this.setCellValue(headerRow, i, headerColumn[i]);
		}
		for (int i = 0, n = resultList.size(); i < n; i++) {
			MykBatchResultDetail result = resultList.get(i);
			Row row = sheet.createRow(i + 1);
			this.setCellValue(row, 0, result.getFilePath());
			this.setCellValue(row, 1, result.getFileName());
			this.setCellValue(row, 2, result.getMessage());
			this.setCellValue(row, 3, result.getDataCount());
		}
		return workbook;
	}
}
