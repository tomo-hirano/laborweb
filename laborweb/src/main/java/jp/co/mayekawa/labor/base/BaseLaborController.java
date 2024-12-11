package jp.co.mayekawa.labor.base;

import java.io.IOException;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.fasterxml.jackson.dataformat.csv.CsvGenerator.Feature;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jp.co.mayekawa.labor.common.MykConfigKey;
import jp.co.mayekawa.labor.common.PagenationHelper;
import jp.co.mayekawa.labor.dto.ConfigForm;
import jp.co.mayekawa.labor.dto.DeleteForm;
import jp.co.mayekawa.labor.dto.DetailForm;
import jp.co.mayekawa.labor.dto.ExecForm;
import jp.co.mayekawa.labor.dto.ResultForm;
import jp.co.mayekawa.labor.model.labor.LaborCsvData;
import jp.co.mayekawa.labor.model.labor.MykBatchResult;
import jp.co.mayekawa.labor.model.labor.MykBatchResultDetail;
import jp.co.mayekawa.labor.model.labor.MykConfig;
import jp.co.mayekawa.labor.model.labor.RumSyu;

/**
 * 既定Controller。
 */
public abstract class BaseLaborController {

	/**
	 * セッションキー：取込結果確認
	 */
	private final String SES_RESULT_FORM = "SES_RESULT_FORM";

	/**
	 * セッションキー：取込データ確認
	 */
	private final String SES_DETAIL_FORM = "SES_DETAIL_FORM";
	
	/**
	 * HttpSession
	 */
	@Autowired
	protected HttpSession session;

	/**
	 * JobLauncher
	 */
	@Autowired
	protected JobLauncher laborJobLauncher;

	/**
	 * サービス取得処理。
	 * 
	 * @return 利用するサービス
	 */
	protected abstract BaseLaborService getService();

	/**
	 * JOB取得処理。
	 * 
	 * @return JOB取得処理。
	 */
	protected abstract Job getJob();

	/**
	 * バッチ実行画面。
	 * 
	 * @param model Model
	 * @param form バッチ実行画面Form
	 * @return バッチ実行画面ファイル名
	 * @throws IOException ディレクトリ一覧取得時
	 * @throws InterruptedException 
	 */
	@GetMapping("/exec")
	public String exec(@ModelAttribute("exec") String exec, Model model, ExecForm form)  {

		model.addAttribute("messageToPath", getService().getMessageToPath());
		model.addAttribute("closingDateList", getService().getBatchExecTermForExec());
		model.addAttribute(form);

		if (!StringUtils.isEmpty(exec)) {
			model.addAttribute("message", "指定した条件で取込処理を開始しました。処理結果は【取込結果確認】よりご確認ください。");
		}

		return "exec";
	}

	/**
	 * バッチ対象ディレクトリ取得処理。
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	@GetMapping("/common/getexecdir")
	@ResponseBody
	public ResponseEntity<List<Map<String, String>>> getExecDirectories() throws IOException, InterruptedException {
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(getService().getExecDirs());
	}

	/**
	 * バッチ実行画面。
	 * 
	 * @param redirectAttributes RedirectAttributes
	 * @param model Model
	 * @param form バッチ実行画面Form
	 * @param bindingResult BindingResult
	 * @return バッチ実行画面ファイル名
	 * @throws IOException ディレクトリ一覧取得時
	 * @throws JobExecutionAlreadyRunningException バッチ実行時
	 * @throws JobRestartException バッチ実行時
	 * @throws JobInstanceAlreadyCompleteException バッチ実行時
	 * @throws JobParametersInvalidException バッチ実行時
	 */
	@PostMapping("/exec")
	public String execBatch(RedirectAttributes redirectAttributes, Model model, @ModelAttribute @Validated ExecForm form, BindingResult bindingResult)
			throws IOException, JobExecutionAlreadyRunningException, JobRestartException,
			JobInstanceAlreadyCompleteException, JobParametersInvalidException {

		if (bindingResult.hasErrors()) {
			// エラーが発生していた場合は、画面を再表示するための設定を行う
			model.addAttribute("closingDateList", getService().getBatchExecTermForExec());
			model.addAttribute(form);
			return "exec";
		}

		JobParametersBuilder builder = new JobParametersBuilder();
		builder.addString("param.execyear", form.getClosingDate().substring(0, 4));
		builder.addString("param.execmonth", form.getClosingDate().substring(4, 6));
		builder.addString("param.note", form.getNote());
		builder.addString("param.execpath", form.getPath());
		builder.addLocalDateTime("date", LocalDateTime.now());

		laborJobLauncher.run(getJob(), builder.toJobParameters());

		// リダイレクト先のURLを作成して戻す
		String url = StringUtils.replace(ServletUriComponentsBuilder.fromCurrentRequestUri().toUriString(),
				ServletUriComponentsBuilder.fromCurrentContextPath().toUriString(), StringUtils.EMPTY);
		Matcher matcher = Pattern.compile("(\\/ri)\\/").matcher(url);
		String path = matcher.find() ? matcher.group(1) : StringUtils.EMPTY;

		return String.format("redirect:%s/done", path);
	}

	/**
	 * バッチ実行完了画面。
	 */
	@GetMapping("/done")
	public String doneBatch() {
		return "exec-done";
	}

	/**
	 * 実行結果取得処理。
	 * 
	 * @param form 実行結果画面Form
	 * @param pageable ページ情報
	 * @return 実行結果
	 */
	private Page<MykBatchResult> getResult(ResultForm form, Pageable pageable) {

		Map<String, Object> param = new HashMap<>();
		param.put("kkiym", form.getClosingDate());
		if (!StringUtils.isEmpty(form.getNote())) {
			param.put("note", form.getNote());
		}

		return getService().getResultData(param, pageable);
	}

	/**
	 * ページネーションヘルパー作成処理。
	 * 
	 * @param page 対象データ
	 * @return ページネーションヘルパー
	 */
	private PagenationHelper makePagenationHelper(Page<?> page) {
		int dispPageSize = Integer.parseInt(this.getService().getConfigValue(MykConfigKey.DISP_PAGE_SIZE));
		return new PagenationHelper(page.getNumber(), page.getSize(), page.getTotalPages(), dispPageSize);
	}

	/**
	 * 取込結果確認Model設定処理。
	 * 
	 * @param model    Model
	 * @param pageable ページ情報
	 * @param form     実行結果Form
	 */
	private void setResultModel(Model model, Pageable pageable, ResultForm form) {
		Page<MykBatchResult> pageData = this.getResult(form, pageable);
		model.addAttribute("page", pageData);
		model.addAttribute("ph", this.makePagenationHelper(pageData));
		model.addAttribute("csvLabel", this.getService().makeCsvBtnLbl(form.getClosingDate()));
		model.addAttribute("isDownloadableCsv", this.getService().isDownloadableCsv(form.getClosingDate()));
	}

	/**
	 * 実行結果画面。
	 * 
	 * @param model Model
	 * @param pageable ページ情報
	 * @param form 実行結果画面Form
	 * @param page ページ番号
	 * @return 実行結果画面ファイル名
	 */
	@GetMapping("/result")
	public String result(Model model, @PageableDefault(size = 10) Pageable pageable, ResultForm form, @RequestParam(name = "page", required = false) String page) {

		// 対象年月の取得
		Map<String, String> batchExecTerm = this.getService().getBatchExecTerm();
		model.addAttribute("closingDateList", batchExecTerm);

		if (!StringUtils.isEmpty(page)) {
			// ページ遷移で移動してきた場合
			ResultForm sessionForm = (ResultForm) session.getAttribute(this.SES_RESULT_FORM);
			this.setResultModel(model, pageable, sessionForm);
			model.addAttribute(sessionForm);

		} else {
			// 初期表示時の場合
			form.setClosingDate(batchExecTerm.entrySet().stream().findFirst().get().getKey());
			this.setResultModel(model, pageable, form);
			model.addAttribute(form);
			// 検索条件をセッションに保存する
			session.setAttribute(this.SES_RESULT_FORM, form);
		}

		return "result";
	}

	/**
	 * 実行結果画面。
	 * 
	 * @param model Model
	 * @param form  実行結果画面Form
	 * @param bindingResult BindingResult
	 * @return 実行結果画面ファイル名
	 */
	@PostMapping("/result")
	public String result(Model model, @PageableDefault(size = 10) Pageable pageable, @ModelAttribute @Validated ResultForm form, BindingResult bindingResult) {
		
		if (!bindingResult.hasErrors()) {
			// エラーが発生していない場合は、検索処理を行う
			this.setResultModel(model, pageable, form);
			// 検索条件をセッションに保存する
			session.setAttribute(this.SES_RESULT_FORM, form);
		}

		model.addAttribute("closingDateList", getService().getBatchExecTerm());
		model.addAttribute(form);

		return "result";
	}

	/**
	 * 取込結果確認詳細画面。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @param model Model
	 * @param pageable ページ情報
	 * @param form 取込結果確認詳細画面
	 * @return 取込結果確認詳細画面ファイル名
	 */
	@GetMapping("/result/view/{jobExecutionId}")
	public String result(@PathVariable Long jobExecutionId, Model model, @PageableDefault(size = 15) Pageable pageable, ResultForm form) {
		Page<MykBatchResultDetail> pageData = this.getService().searchMykBatchResult(jobExecutionId, pageable);
		model.addAttribute("page", pageData);
		model.addAttribute("ph", this.makePagenationHelper(pageData));
		return "result-view";
	}

	/**
	 * エクセル出力処理。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @param response HttpServletResponse
	 * @return エクセルファイル
	 * @throws IOException Excel出力時
	 */
	@GetMapping("/result/dtl/{jobExecutionId}")
	public ResponseEntity<StreamingResponseBody> downloadResultDetail(@PathVariable Long jobExecutionId, HttpServletResponse response) throws IOException {

		// ファイル名を作成
		String fileName = MessageFormat.format(getService().getConfigValue(MykConfigKey.DTL_EXCEL_FILE),
				LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.header(
						HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment()
						.filename(URLEncoder.encode(fileName, "UTF-8"))
						.build().toString())
				.body(os -> this.getService().createResultDetailWorkbook(jobExecutionId).write(os));
	}

	/**
	 * CSV出力処理。
	 * 
	 * @param kkiym 対象期間
	 * @param response HttpServletResponse
	 * @return CSV出力
	 * @throws IOException CSV出力時
	 */
	@GetMapping("/result/csv/{kkiym}")
	public ResponseEntity<StreamingResponseBody> downloadLaborCsv(@PathVariable String kkiym, HttpServletResponse response) throws IOException {

		// ファイル名を作成
		String fileName = MessageFormat.format(getService().getConfigValue(MykConfigKey.RUMSYU_CSV_FILE),
				StringUtils.right(kkiym, 4), LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
		
		// JOB実行ID経由で対象データを取得する
		List<LaborCsvData> laborCsvData = getService().getLaborCsvData(kkiym);

		CsvMapper mapper = CsvMapper.builder().enable(Feature.ALWAYS_QUOTE_EMPTY_STRINGS).enable(Feature.ALWAYS_QUOTE_STRINGS).build();
		CsvSchema schema = mapper.schemaFor(LaborCsvData.class).withHeader().withLineSeparator("\r\n");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment()
                        .filename(URLEncoder.encode(fileName, "UTF-8"))
                        .build().toString())
                .body(os -> os.write(mapper.writer(schema).writeValueAsString(laborCsvData).getBytes("MS932")));
    }

	/**
	 * 取込データ確認 検索処理。
	 * 
	 * @param form     取込データ確認画面
	 * @param pageable ページ情報
	 * @return 検索結果
	 */
	private Page<RumSyu> searchRumSyuData(DetailForm form, Pageable pageable) {
		RumSyu rumSyu = new RumSyu();
		rumSyu.setKkiym(form.getKkiym());
		if (!StringUtils.isEmpty(form.getTancd())) {
			rumSyu.setTancd(form.getTancd());
		}
		if (!StringUtils.isEmpty(form.getNote())) {
			rumSyu.setNote(form.getNote());
		}
		return this.getService().searchRumSyuData(rumSyu, pageable);
	}

	/**
	 * データ明細画面。
	 * 
	 * @param model Model
	 * @param pageable ページ情報
	 * @param form データ明細画面
	 * @param page ページ番号
	 * @return データ明細画面ファイル名
	 */
	@GetMapping("/detail")
	public String detail(Model model, @PageableDefault(size = 10) Pageable pageable, DetailForm form, @RequestParam(name = "page", required = false) String page) {

		if (!StringUtils.isEmpty(page)) {
			// 検索処理
			DetailForm sessionForm = (DetailForm) session.getAttribute(this.SES_DETAIL_FORM);

			Page<RumSyu> pageData = this.searchRumSyuData(sessionForm, pageable);
			model.addAttribute("page", pageData);
			// ページ情報
			model.addAttribute("ph", this.makePagenationHelper(pageData));
			model.addAttribute(sessionForm);
		} else {
			// 通常遷移
			model.addAttribute(form);
		}

		model.addAttribute("kkiymList", getService().getBatchExecTerm());

		return "detail";
	}

	/**
	 * データ明細画面。
	 * 
	 * @param model Model
	 * @param pageable ページ情報
	 * @param form データ明細画面
	 * @param bindingResult BindingResult
	 * @return データ明細画面ファイル名
	 */
	@PostMapping("/detail")
	public String detail(Model model, @PageableDefault(size = 10) Pageable pageable, @ModelAttribute @Validated DetailForm form, BindingResult bindingResult) {

		if (!bindingResult.hasErrors()) {
			// 検索処理
			Page<RumSyu> pageData = this.searchRumSyuData(form, pageable);
			model.addAttribute("page", pageData);
			// ページ情報
			model.addAttribute("ph", this.makePagenationHelper(pageData));
			// 検索条件をセッションに保存する
			session.setAttribute(this.SES_DETAIL_FORM, form);
		}

		model.addAttribute("kkiymList", getService().getBatchExecTerm());
		model.addAttribute(form);
		return "detail";
	}

	/**
	 * 取込データ削除画面。
	 * 
	 * @param model Model
	 * @param form 取込データ削除画面
	 * @return 取込データ削除ファイル名
	 */
	@GetMapping("/delete")
	public String delete(Model model, DeleteForm form) {
		model.addAttribute("kkiymList", getService().getBatchExecTerm());
		model.addAttribute(form);
		return "delete";
	}

	/**
	 * 取込データ削除画面。
	 * 
	 * @param model Model
	 * @param form 取込データ削除画面
	 * @param bindingResult BindingResult
	 * @return 取込データ削除ファイル名
	 */
	@PostMapping("/delete")
	public String delete(Model model, @ModelAttribute @Validated DeleteForm form, BindingResult bindingResult) {
		if (!bindingResult.hasErrors()) {
			// エラーが発生していない場合は、検索処理を行う
			RumSyu rumSyu = new RumSyu();
			rumSyu.setKkiym(form.getKkiym());
			rumSyu.setTancd(form.getTancd());
			if (!StringUtils.isEmpty(form.getNote())) {
				rumSyu.setNote(form.getNote());
			}
			model.addAttribute("resultList", getService().getRumSyuData(rumSyu));
			// 検索条件はセッションに保存する。
			session.setAttribute("deleteForm", form);
		}

		model.addAttribute("kkiymList", getService().getBatchExecTerm());
		model.addAttribute(form);
		return "delete";
	}

	/**
	 * 取込データ削除。
	 * 
	 * @param model Model
	 * @return 取込データ削除ファイル名
	 */
	@PostMapping("/execDelete")
	public String execDelete(Model model) {

		DeleteForm form = (DeleteForm) session.getAttribute("deleteForm");
		
		Map<String, Object> param = new HashMap<>();
		param.put("kkiym", form.getKkiym());
		param.put("tancd", form.getTancd());
		if (!StringUtils.isEmpty(form.getNote())) {
			param.put("note", form.getNote());
		}
		this.getService().deleteRumSyu(param);

		model.addAttribute("kkiymList", getService().getBatchExecTerm());
		model.addAttribute(new DeleteForm());

		model.addAttribute("message", "削除しました。");

		return "delete";
	}

	/**
	 * 設定確認・変更画面
	 * 
	 * @param model Model
	 * @param form 設定確認・変更画面
	 * @return 設定確認・変更画面ファイル名
	 */
	@GetMapping("/config")
	public String config(Model model, ConfigForm form) {
		form.setK001(this.getService().getConfigValue(MykConfigKey.END_OF_CLOSING));
		model.addAttribute(form);

		return "config";
	}

	/**
	 * 設定確認・変更画面
	 * 
	 * @param model Model
	 * @param form 設定確認・変更画面
	 * @param bindingResult BindingResult
	 * @return 設定確認・変更画面ファイル名
	 */
	@PostMapping("/config")
	public String config(Model model, @ModelAttribute @Validated ConfigForm form, BindingResult bindingResult) {

		MykConfig mykConfig = new MykConfig();
		mykConfig.setConfigKey(MykConfigKey.END_OF_CLOSING);
		mykConfig.setConfigValue(form.getK001());
		
		List<MykConfig> mykConfigList = new ArrayList<>();
		mykConfigList.add(mykConfig);

		this.getService().updateConfig(mykConfigList);

		model.addAttribute("message", "更新しました。");
		model.addAttribute(form);
		return "config";
		
	}
}
