package io.github.tranvanmanh9325.todolist.auth;

import java.util.List;
import java.util.Locale;

/** The languages emails are written in, matching the clients. English when nothing else fits. */
public enum MailLanguage {
  EN("Your To-Do List password reset code",
      "Your verification code is %s\nIt expires in 10 minutes. If you did not ask for it, ignore this email."),
  VI("Mã đặt lại mật khẩu To-Do List",
      "Mã xác minh của bạn là %s\nMã hết hạn sau 10 phút. Nếu bạn không yêu cầu, hãy bỏ qua email này."),
  ZH("To-Do List 密码重置验证码",
      "您的验证码是 %s\n10 分钟内有效。如果并非您本人操作，请忽略此邮件。"),
  KO("To-Do List 비밀번호 재설정 코드",
      "인증 코드는 %s 입니다.\n10분 후 만료됩니다. 요청하지 않으셨다면 이 메일을 무시하세요."),
  JA("To-Do List パスワード再設定コード",
      "認証コードは %s です。\n有効期限は10分です。心当たりがない場合は、このメールを無視してください。");

  private final String subject;
  private final String body;

  MailLanguage(String subject, String body) {
    this.subject = subject;
    this.body = body;
  }

  String subject() {
    return subject;
  }

  String body(String code) {
    return body.formatted(code);
  }

  /** Reads an Accept-Language header in order of preference. */
  static MailLanguage from(String header) {
    if (header == null || header.isBlank()) {
      return EN;
    }
    List<Locale.LanguageRange> ranges;
    try {
      ranges = Locale.LanguageRange.parse(header);
    } catch (IllegalArgumentException e) {
      return EN;
    }
    for (var range : ranges) {
      Locale locale = Locale.forLanguageTag(range.getRange());
      if (isTraditionalChinese(locale)) {
        continue;
      }
      for (var language : values()) {
        if (language.name().equalsIgnoreCase(locale.getLanguage())) {
          return language;
        }
      }
    }
    return EN;
  }

  private static boolean isTraditionalChinese(Locale locale) {
    if (!"zh".equals(locale.getLanguage()) || "Hans".equals(locale.getScript())) {
      return false;
    }
    return "Hant".equals(locale.getScript()) || List.of("TW", "HK", "MO").contains(locale.getCountry());
  }
}
