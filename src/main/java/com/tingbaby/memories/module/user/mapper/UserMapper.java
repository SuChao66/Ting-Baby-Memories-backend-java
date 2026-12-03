package com.tingbaby.memories.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.tingbaby.memories.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 继承 BaseMapper 就自带 insert / selectById / updateById / deleteById / selectOne / selectList。
 * 账号模块全是单表操作，不需要写 XML。
 */
@Mapper
public interface UserMapper extends BaseMapper<User>{
}
