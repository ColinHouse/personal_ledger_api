package com.wu.util;

import cn.hutool.core.lang.Singleton;
import java.io.Serializable;

/*
  真实场景一：垂直拆分（主表 + 详情表）
  假设你的系统特别大，user 表的字段太多了。每次登录只需查账号密码，但每次查都要把几十个字段（如家庭住址、个人简介等大文本）全捞出来，太慢了。
  这时候我们会垂直拆分：
  user 表：只存核心数据（id, username, password, status）。
  user_profile 表：存扩展数据（user_id, avatar, address, bio）。
  这个时候的代码，只会生成【一个】雪花 ID，两张表共享！
  ------------------------------
  真实场景二：水平分表（Sharding）
  假设你的项目爆火，用户量突破了 5000 万。MySQL 单表存 5000 万条数据会卡死。
  这时候我们会水平拆分，把原来的一张 user 表，拆成 user_0 到 user_9 共 10 张表。
  这时候的逻辑是：用户数据只会存进其中【一张】表，但 ID 必须用雪花算法。
  */


/**
 * 雪花算法工具类
 * 结构：1位符号(0) + 41位时间戳 + 5位数据中心 + 5位机器ID + 12位序列号
 */
public class SnowFlake implements Serializable {

    // 起始时间戳 (2025-01-01)，一旦确定不可更改，否则 ID 会重复
    private static final long START_STMP = 1735689600000L;

    // 各部分占用的位数
    private static final long SEQUENCE_BIT = 12L; // 序列号
    private static final long MACHINE_BIT = 5L;   // 机器标识
    private static final long DATACENTER_BIT = 5L; // 数据中心

    // 各部分最大值 (通过位运算计算：-1L ^ (-1L << bits))
    private static final long MAX_DATACENTER_NUM = ~(-1L << DATACENTER_BIT);
    private static final long MAX_MACHINE_NUM = ~(-1L << MACHINE_BIT);
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BIT);

    // 位移偏移量
    private static final long MACHINE_LEFT = SEQUENCE_BIT;
    private static final long DATACENTER_LEFT = SEQUENCE_BIT + MACHINE_BIT;
    private static final long TIMESTAMP_LEFT = DATACENTER_LEFT + DATACENTER_BIT;

    private final long datacenterId;
    private final long machineId;
    private long sequence = 0L;
    private long lastStmp = -1L;

    public SnowFlake(long datacenterId, long machineId) {
        if (datacenterId > MAX_DATACENTER_NUM || datacenterId < 0) {
            throw new IllegalArgumentException("datacenterId 超出范围");
        }
        if (machineId > MAX_MACHINE_NUM || machineId < 0) {
            throw new IllegalArgumentException("machineId 超出范围");
        }
        this.datacenterId = datacenterId;
        this.machineId = machineId;
    }

    /**
     * 产生下一个ID (线程安全)
     */
    public synchronized long nextId() {
        long currStmp = getCurrentTimestamp();

        // 防止时钟回拨
        if (currStmp < lastStmp) {
            throw new RuntimeException("时钟回拨，拒绝生成 ID");
        }

        if (currStmp == lastStmp) {
            // 同一毫秒内，自增序列号
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // 同一毫秒序列号溢出
            if (sequence == 0L) {
                currStmp = getNextMill();
            }
        } else {
            // 不同毫秒，序列号置0
            sequence = 0L;
        }

        lastStmp = currStmp;

        // 核心位移拼接逻辑
        return (currStmp - START_STMP) << TIMESTAMP_LEFT // 时间戳移到最左边
                | (datacenterId << DATACENTER_LEFT)      // 中间是数据中心
                | (machineId << MACHINE_LEFT)            // 接着是机器码
                | sequence;                              // 最后是序列号
    }

    private long getNextMill() {
        long mill = getCurrentTimestamp();
        while (mill <= lastStmp) {
            mill = getCurrentTimestamp();
        }
        return mill;
    }

    private long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 获取全局单例 (默认 1, 1)
     */
    public static Long getDefaultSnowFlakeId() {
        // 使用 hutool 的 Singleton 保证工具类在 JVM 唯一
        return Singleton.get(SnowFlake.class, 1L, 1L).nextId();
    }
}