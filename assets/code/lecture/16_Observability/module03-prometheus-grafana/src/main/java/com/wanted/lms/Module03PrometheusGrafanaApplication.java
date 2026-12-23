package com.wanted.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/* comment.
 *   module03. Prometheus · Grafana - 시간 축에 쌓고 한 화면에서 알아차리기 (http/prometheus.http)
 *   코드는 module02 와 같다. 의존성 하나(micrometer-registry-prometheus)와 /actuator/prometheus 노출만 더했다. ([module03])
 *   Prometheus 설정 : 이 모듈 폴더의 prometheus.yml (실행 명령은 파일 맨 위)
 *   대시보드 : 이 모듈 폴더의 lms-dashboard.json 을 Grafana 에 Import 한다. (docs/grafana-dashboard.md 6절)
 *  */
@EnableAsync
@SpringBootApplication
public class Module03PrometheusGrafanaApplication {

    public static void main(String[] args) {
        SpringApplication.run(Module03PrometheusGrafanaApplication.class, args);
    }
}
