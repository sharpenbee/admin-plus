package com.lrs.common.constant;

public interface SystemConst {

    interface OperateLogStatus {
        int SUCCESS = 0;
        int FAIL = 1;
    }

    interface LoginInfoStatus {
        String SUCCESS = "0";
        String FAIL = "1";
    }

    interface JobStatus {
        int RUNNING = 1;
        int STOPPED = 2;
    }

    interface JobLogStatus {
        int SUCCESS = 1;
        int FAIL = 2;
    }

    interface JobConcurrent {
        int ALLOW = 1;
        int DISALLOW = 2;
    }
}
