/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie。
 * 文件职责：测试类，用于检查相关代码在示例输入下的行为。
 * 阅读位置：从测试方法的准备、执行和断言追踪被测逻辑。
 */
package com.gouyan.movie;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;

class MovieApplicationYamlTest {

    // loadsBaseAndInstanceProfilesWithoutDuplicateKeys。方法中调用 loader.load。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void loadsBaseAndInstanceProfilesWithoutDuplicateKeys() throws IOException {
        YamlPropertySourceLoader loader = new YamlPropertySourceLoader();
        // for 依次遍历 new String[]{"application.yml", "application-movie-a.yml", "application-movie-b.yml"}，每轮用 filename 表示当前元素。
        for (String filename : new String[]{"application.yml", "application-movie-a.yml", "application-movie-b.yml"}) {
            assertFalse(loader.load(filename, new ClassPathResource(filename)).isEmpty(), filename);
        }
    }
}
