package com.edu.project.unitTest;

import com.edu.project.entity.Account;

public final class AccountFixture {

  public static final String USERNAME = "student";
  public static final String EMAIL = "nhatnm@fpt.edu.vn";
  public static final String PASSWORD = "123456";

  private AccountFixture() {
  }

  public static Account newStudent() {
    return Account.builder()
        .username("student_new01")
        .email("khoatm01@fpt.edu.vn")
        .password(PASSWORD)
        .fullname("Trần Minh Khoa")
        .role("STUDENT")
        .active(true)
        .build();
  }

  public static Account student() {
    return Account.builder()
        .id(1)
        .username(USERNAME)
        .email(EMAIL)
        .password(PASSWORD)
        .fullname("Test Student")
        .role("STUDENT")
        .active(true)
        .build();
  }

  public static Account lockedStudent() {
    Account account = student();
    account.setActive(false);
    return account;
  }
}