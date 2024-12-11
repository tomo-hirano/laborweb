package jp.co.mayekawa.labor.base;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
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
import org.apache.ibatis.session.RowBounds;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import jp.co.mayekawa.labor.common.CommonUtils;
import jp.co.mayekawa.labor.common.MykConfigKey;
import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.ConfigMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;
import jp.co.mayekawa.labor.model.labor.LaborCsvData;
import jp.co.mayekawa.labor.model.labor.MykBatchResult;
import jp.co.mayekawa.labor.model.labor.MykBatchResultDetail;
import jp.co.mayekawa.labor.model.labor.MykConfig;
import jp.co.mayekawa.labor.model.labor.RumSyu;

/**
 * 既定Service。
 */
public abstract class BaseLaborService {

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
	 * 対象ディレクトリ用メッセージ取得処理。
	 * 
	 * @return メッセージ文字列
	 */
	protected abstract String getMessageToPath();
	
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
	 * @param param    入力パラメータ
	 * @param pageable ページ情報
	 * @return 実行結果
	 */
	public Page<MykBatchResult> getResultData(Map<String, ?> param, Pageable pageable) {
		// ページ情報を作成
		RowBounds rowBounds = new RowBounds((int) pageable.getOffset(), pageable.getPageSize());

		List<MykBatchResult> resultList = this.getBatchResultMapper().select(param, rowBounds);
		resultList.stream().forEach(record -> {
			// ステータス
			if (StringUtils.equals(BatchStatus.COMPLETED.name(), record.getStatus())) {
				record.setDispStatus("○");
			} else {
				record.setDispStatus("×");
			}

			// 終了コード
			if (StringUtils.equals(ExitStatus.COMPLETED.getExitCode(), record.getExitCode())) {
				record.setDispExitCode("○");
			} else {
				record.setDispExitCode("×");
			}

			// 終了メッセージ
			if (StringUtils.equals(BatchStatus.STARTED.name(), record.getStatus())
					&& StringUtils.isEmpty(record.getExitMessage())) {
				record.setExitMessage("現在実行中です。完了までしばらくお待ちください。");
			}
		});

		// 総件数を取得
		long totalCount = this.getBatchResultMapper().count(param);

		return new PageImpl<>(resultList, pageable, totalCount);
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

		List<MykBatchResultDetail> resultList = this.getBatchResultDetailMapper().select(jobExecutionId.longValue());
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
    public Map<String, String> getBatchExecTermForExec() {

        DateTimeFormatter labelFormatter = DateTimeFormatter.ofPattern("yyyy年MM月");
        DateTimeFormatter keyFormatter = DateTimeFormatter.ofPattern("yyyyMM");

        int endOfClosing = Integer.parseInt(getConfigValue(MykConfigKey.END_OF_CLOSING));

        Map<String, String> map = new TreeMap<>(new Comparator<String>() {
            public int compare(String m, String n) {
                return m.compareTo(n) * -1;
            }
        });

        LocalDate now = LocalDate.now();

        // 取込月切替日を元に日付を取得する。
        LocalDate targetDate = now;
        int endOfMonth = now.withDayOfMonth(1).plusMonths(1).minusDays(1).getDayOfMonth();
        targetDate = (endOfMonth < endOfClosing) ? now.withDayOfMonth(endOfMonth) : now.withDayOfMonth(endOfClosing);
        // 現在日付 < 取込付切替日を元にした日付 の場合、現在日付 - 1ヶ月から実行年月を作成する。
        boolean isBefore = now.isBefore(targetDate);

        boolean readLastLabor = false;
        if (now.getMonthValue() == 1 && now.getDayOfMonth() < endOfClosing) {
            // 1/1 <= 現在日付 < 取込付切替日 の場合
            // 12/21～12/31 分の取込を行う想定なので、その取込を可能にしておく。
            readLastLabor = true;
        } else if (isBefore) {
            // 上記以外で、取込月切替日より前の日付だった場合は、開始月を減らす
            now = now.minusMonths(1);
        }

        int pastTerm = Integer.parseInt(getConfigValue(MykConfigKey.PAST_TERM));
        for (int i = 0; i < pastTerm; i++) {
            LocalDate listDate = now.minusMonths(i);
            if (listDate.getMonthValue() == 1) {
                // 1月は、ラベルが少し特殊なので、手動でラベルを変更しておく
                if (!readLastLabor) {
                    map.put(listDate.format(keyFormatter), listDate.format(labelFormatter) + "②");
                }
                map.put(listDate.minusYears(1).format(DateTimeFormatter.ofPattern("yyyy")) + "13",
                        listDate.format(labelFormatter) + "①（～12月末）");
                continue;
            }
            map.put(listDate.format(keyFormatter), listDate.format(labelFormatter));
        }

        return map;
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

		// 取込月切替日を元に日付を取得する。
		LocalDate targetDate = now;
		int endOfMonth = now.withDayOfMonth(1).plusMonths(1).minusDays(1).getDayOfMonth();
		targetDate = (endOfMonth < endOfClosing) ? now.withDayOfMonth(endOfMonth) : now.withDayOfMonth(endOfClosing);
		// 現在日付 < 取込付切替日を元にした日付 の場合、現在日付 - 1ヶ月から実行年月を作成する。
		boolean isBefore = now.isBefore(targetDate);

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
		CommonUtils.getDirList(path, skipDir).stream().forEach((data) -> {
			String value = StringUtils.remove(data.toString(), path.toString());
			Map<String, String> map = new HashMap<>();
			map.put("label", value);
			map.put("value", value);
			ret.add(map);
		});

		// ディレクトリ名でソートする
		ret.sort(Comparator.comparing((Map<String, String> map) -> map.get("label")));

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
	 * CSVダウンロード判定フラグ。
	 * 
	 * @param rumsyu 労務集計
	 * @return ダウンロードできる場合はtrue、そうでなければfalse
	 */
	public boolean isDownloadableCsv(String kkiym) {
		// 元々正常な取込完了バッチの存在を確認していたが
		// CSVをOBICに取り込む際、ユーザIDの登録状況によって取り込めない場合があることから
		// その判断を早く実施したいとの要望から、CSVの出力対象が一件以上あれば、ダウンロードできるようにする
		return this.getRumSyuMapper().countCsvData(kkiym) > 0;
	}

	/**
	 * 検索処理。
	 * 
	 * @param rumsyu 労務集計
	 * @return 検索結果
	 */
	public Page<RumSyu> searchRumSyuData(RumSyu rumsyu, Pageable pageable) {

		// ページ情報を作成
		RowBounds rowBounds = new RowBounds((int)pageable.getOffset(), pageable.getPageSize());
		// 検索
		List<RumSyu> resultList = this.getRumSyuMapper().select(rumsyu, rowBounds);
		resultList.stream().forEach(record -> {
			String kkiym = record.getKkiym();
			record.setDispKkiym(
					String.format("%s/%s", StringUtils.substring(kkiym, 2, 4), StringUtils.substring(kkiym, 4, 6)));
		});
		// 総件数を取得
		long totalCount = this.getRumSyuMapper().count(rumsyu);

		return new PageImpl<>(resultList, pageable, totalCount);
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
	 * テンプレートファイル取得処理。
	 * 
	 * @return テンプレートファイル
	 * @throws IOException ファイル出力時
	 */
	private InputStream getTemplateFile() throws IOException {

		// テンプレートファイルを取得する
		String templateExcelFile = this.getConfigValue(MykConfigKey.TEMPLATE_EXCEL_FILE);

		// テンプレートファイルから新しい対象エクセルファイルを作成する
		ClassPathResource resource = new ClassPathResource(templateExcelFile);
		File file = resource.getFile();
		try (final InputStream is = resource.getInputStream()) {
			final byte[] data = new byte[(int) file.length()];
			is.read(data);
			return new ByteArrayInputStream(data);
		}
	}

	/**
	 * 労務費集計表取込明細取得処理。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @param pageable ページ情報
	 * @return 労務費集計表取込明細情報
	 */
	public Page<MykBatchResultDetail> searchMykBatchResult(Long jobExecutionId, Pageable pageable) {

		// ページ情報を作成
		RowBounds rowBounds = new RowBounds((int) pageable.getOffset(), pageable.getPageSize());

		// パスを取得
		Path path = Paths.get(getConfigValue(MykConfigKey.FILE_ROOT_PATH));

		// データ取得
		List<MykBatchResultDetail> resultList = this.getBatchResultDetailMapper().select(jobExecutionId.longValue(), rowBounds);

		for (MykBatchResultDetail mykBatchResultDetail : resultList) {
			// ファイルパスの一部を削除
			mykBatchResultDetail.setFilePath(StringUtils.remove(mykBatchResultDetail.getFilePath(), path.toString()));
		}

		long totalCount = this.getBatchResultDetailMapper().count(jobExecutionId.longValue());

		return new PageImpl<>(resultList, pageable, totalCount);
	}

    /**
     * 労務費集計表取込明細エクセルファイル作成処理。
     * 
     * @param jobExecutionId Job実行ID
     * @return 労務費集計表取込明細エクセルファイル
     * @throws IOException ファイル出力時
     */
    public Workbook createResultDetailWorkbook(Long jobExecutionId) throws IOException {

        // 対象となるログ情報を取得する
        List<MykBatchResultDetail> resultList = this.getResultDetailData(jobExecutionId);

        Workbook workbook = new XSSFWorkbook(this.getTemplateFile());
        short defaultRowHeight = workbook.getSheetAt(0).getDefaultRowHeight();
        // 最初のシートを取得する
        Sheet sheet = workbook.getSheetAt(0);

        for (int i = 0, n = resultList.size(); i < n; i++) {
            int j = 0;
            MykBatchResultDetail result = resultList.get(i);
            Row row = sheet.createRow(i + 1);
            row.setHeight(defaultRowHeight);
            this.setCellValue(row, j++, result.getFilePath());
            this.setCellValue(row, j++, result.getFileName());
            this.setCellValue(row, j++, result.getTanCd());
            this.setCellValue(row, j++, result.getMessage());
            this.setCellValue(row, j++, result.getDataCount());
        }

        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }

        return workbook;
    }

	/**
	 * 設定更新処理。
	 * 
	 * @param keyValues 設定更新条件群
	 */
	public void updateConfig(List<MykConfig> mykConfigList) {
		mykConfigList.stream().forEach((mykConfig) -> {
			this.getConfigMapper().updateConfigValue(mykConfig);
		});
	}

	/**
	 * 労務費集計削除処理。
	 * 
	 * @param map 削除条件
	 * @return 削除件数
	 */
	public int deleteRumSyu(Map<String, Object> map) {
		return this.getRumSyuMapper().delete(map);
	}

	/**
	 * CSVダウンロードボタンラベル作成処理。
	 * 
	 * @param kkiym 会計年度
	 * @return ラベル名
	 */
	public String makeCsvBtnLbl(String kkiym) {
		return String.format(this.getConfigValue(MykConfigKey.CSV_DOWNLOAD_LABEL), StringUtils.substring(kkiym, 2, 4),
				StringUtils.substring(kkiym, 4, 6));
	}
}
