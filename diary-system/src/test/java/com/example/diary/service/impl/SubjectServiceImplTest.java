package com.example.diary.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.example.diary.dto.response.SubjectVO;
import com.example.diary.entity.Subject;
import com.example.diary.mapper.SubjectMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * SubjectServiceImpl 单元测试
 * 使用Mockito隔离数据库，验证学科列表与详情转换
 *
 * @author diary-system
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("学科服务业务逻辑测试")
class SubjectServiceImplTest {

    @Mock
    private SubjectMapper subjectMapper;

    @InjectMocks
    private SubjectServiceImpl subjectService;

    /**
     * 初始化实体元数据缓存
     * LambdaQueryWrapper 解析列名依赖 TableInfo 缓存，脱离Spring容器时需要手动注册
     */
    @BeforeAll
    static void initTableInfoCache() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setDbConfig(new GlobalConfig.DbConfig());
        globalConfig.setSqlInjector(new DefaultSqlInjector());
        GlobalConfigUtils.setGlobalConfig(configuration, globalConfig);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), Subject.class);
    }

    @Test
    @DisplayName("查询全部学科时返回转换后的视图对象")
    void listAll_shouldConvertEntities() {
        Subject chinese = buildSubject(1L, "语文", "#ff6b6b", "📖", 1);
        Subject math = buildSubject(2L, "数学", "#4f8cff", "🔢", 2);
        when(subjectMapper.selectList(any())).thenReturn(List.of(chinese, math));

        List<SubjectVO> result = subjectService.listAll();

        assertEquals(2, result.size());
        assertEquals("语文", result.get(0).getName());
        assertEquals("#ff6b6b", result.get(0).getColor());
        assertEquals("🔢", result.get(1).getIcon());
    }

    @Test
    @DisplayName("学科表为空时返回空列表而不是null")
    void listAll_shouldReturnEmptyList() {
        when(subjectMapper.selectList(any())).thenReturn(null);

        List<SubjectVO> result = subjectService.listAll();

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("学科ID非法时不查库直接返回null")
    void getById_shouldReturnNullWhenIdInvalid() {
        assertNull(subjectService.getById(null));
        assertNull(subjectService.getById(0L));
        verify(subjectMapper, never()).selectById(any());
    }

    @Test
    @DisplayName("学科不存在时返回null")
    void getById_shouldReturnNullWhenNotFound() {
        when(subjectMapper.selectById(99L)).thenReturn(null);

        assertNull(subjectService.getById(99L));
    }

    @Test
    @DisplayName("学科存在时返回对应视图对象")
    void getById_shouldReturnVO() {
        when(subjectMapper.selectById(2L)).thenReturn(buildSubject(2L, "数学", "#4f8cff", "🔢", 2));

        SubjectVO vo = subjectService.getById(2L);

        assertEquals(2L, vo.getId());
        assertEquals("数学", vo.getName());
        assertEquals("#4f8cff", vo.getColor());
    }

    /**
     * 构造学科实体
     *
     * @param id    主键
     * @param name  学科名称
     * @param color 主题色
     * @param icon  图标
     * @param sort  排序号
     * @return 学科实体
     */
    private Subject buildSubject(Long id, String name, String color, String icon, Integer sort) {
        Subject subject = new Subject();
        subject.setId(id);
        subject.setName(name);
        subject.setColor(color);
        subject.setIcon(icon);
        subject.setSort(sort);
        return subject;
    }
}