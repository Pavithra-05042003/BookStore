
package com.bookstore.core.constants;

public final class WorkflowConstants {

    private WorkflowConstants() {

    }

    public static final String US_PATH = "/content/bookstore/us";

    public static final String IN_PATH = "/content/bookstore/in";

    public static final String CN_PATH = "/content/bookstore/cn";

    public static final String US_LOCALE = "us";

    public static final String IN_LOCALE = "in";

    public static final String CN_LOCALE = "cn";

    public static final String LOCALE_KEY = "locale";

    public static final String US_APPROVER = "bookstore-us";

    public static final String IN_APPROVER = "bookstore-in";

    public static final String CN_APPROVER = "bookstore-cn";

    public static final String DEFAULT_APPROVER = "admin";

    public static final String MAIL_SUBJECT = "Welcome To AEM Platform";

    public static final String MAIL_BODY = "USER approved mail";

    public static final String FROM_MAIL = "gangapavithrapavithra@gmail.com";

    public static final String PROFILE_EMAIL = "./profile/email";

    public static final String LAST_MODIFIED_BY = "jcr:lastModifiedBy";

    public static final String APPROVAL_COMMENT = "approvalComment";

    public static final String WORKFLOW_ACTION = "workflowAction";

    public static final String ACTION_APPROVE = "approve";

    public static final String ACTION_REJECT = "reject";


    public static final String APPROVE_MAIL_BODY =
            "Your page has been approved and activated.";

    public static final String REJECT_MAIL_BODY =
            "Your page has been rejected.";


}