package com.shiguang.takeout.console;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 应用启动后在控制台循环读取员工编号并打印对应员工，输入 exit 退出。
 */
@Component
@RequiredArgsConstructor
public class EmployeeConsoleRunner implements CommandLineRunner {

    private final EmployeeService employeeService;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) {
        Thread thread = new Thread(this::loop, "employee-console");
        thread.setDaemon(true);
        thread.start();
    }

    private void loop() {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.println("========== 员工控制台查询（输入 exit 退出） ==========");
        while (true) {
            System.out.print("请输入员工编号: ");
            String line;
            try {
                line = reader.readLine();
            } catch (Exception e) {
                return;
            }
            if (line == null) {
                return;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            if ("exit".equalsIgnoreCase(line)) {
                System.out.println("已退出控制台查询，Web 服务继续运行");
                return;
            }
            long id;
            try {
                id = Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("编号必须是数字，请重新输入");
                continue;
            }
            Employee employee = employeeService.getById(id);
            if (employee == null) {
                System.out.println("编号 " + id + " 没有对应的员工");
                continue;
            }
            try {
                System.out.println(objectMapper.writeValueAsString(employee));
            } catch (Exception e) {
                System.out.println(employee);
            }
        }
    }
}
