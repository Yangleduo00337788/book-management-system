package com.book.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.common.Result;
import com.book.entity.SysMenu;
import com.book.mapper.SysMenuMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final SysMenuMapper menuMapper;

    @Operation(summary = "获取菜单树")
    @GetMapping("/tree")
    public Result<List<SysMenu>> getMenuTree() {
        List<SysMenu> allMenus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getStatus, 1)
                        .orderByAsc(SysMenu::getSortOrder)
        );

        // 构建树结构
        Map<Long, List<SysMenu>> parentMap = allMenus.stream()
                .filter(m -> m.getParentId() != null && m.getParentId() > 0)
                .collect(Collectors.groupingBy(SysMenu::getParentId));

        List<SysMenu> tree = allMenus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                .peek(m -> m.setChildren(getChildren(m.getId(), parentMap)))
                .collect(Collectors.toList());

        return Result.success(tree);
    }

    private List<SysMenu> getChildren(Long parentId, Map<Long, List<SysMenu>> parentMap) {
        List<SysMenu> children = parentMap.getOrDefault(parentId, new ArrayList<>());
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), parentMap));
        }
        return children;
    }
}
