# 校园跑腿系统 API 接口文档

## 文档说明

- **协议**: HTTPS
- **基础路径**: `/api/v1`
- **数据格式**: JSON
- **编码**: UTF-8
- **时间格式**: `yyyy-MM-dd HH:mm:ss`

### 通用响应格式

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": []
}
```

### 错误响应格式

```json
{
    "code": 5000,
    "msg": "错误信息",
    "data": null
}
```

### 响应码说明

| 响应码 | 说明 |
| :--- | :--- |
| 2000 | 成功 |
| 4000 | 请求参数错误 |
| 4001 | 未登录或登录失效 |
| 4002 | 权限不足 |
| 5000 | 服务器内部错误 |

---

## 一、用户模块

### 1.1 用户注册

**请求**: `POST /api/v1/user/register`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | String | 是 | 用户昵称 |
| loginName | String | 是 | 登录账号（唯一） |
| password | String | 是 | 密码（6-20位） |
| phone | String | 是 | 手机号（唯一） |
| schoolId | Long | 是 | 学校ID |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "注册成功",
    "data": {
        "userId": 1,
        "username": "张三",
        "loginName": "zhangsan",
        "phone": "13800138000",
        "schoolId": 1,
        "role": 1,
        "creditScore": 100
    }
}
```

### 1.2 用户登录

**请求**: `POST /api/v1/user/login`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| loginName | String | 是 | 登录账号/手机号 |
| password | String | 是 | 密码 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "登录成功",
    "data": {
        "userId": 1,
        "username": "张三",
        "loginName": "zhangsan",
        "phone": "13800138000",
        "avatar": "",
        "role": 1,
        "creditScore": 100,
        "token": "jwt-token-string"
    }
}
```

### 1.3 退出登录

**请求**: `POST /api/v1/user/logout`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "退出成功",
    "data": null
}
```

### 1.4 获取个人信息

**请求**: `GET /api/v1/user/profile`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "userId": 1,
        "username": "张三",
        "loginName": "zhangsan",
        "phone": "13800138000",
        "avatar": "https://example.com/avatar.jpg",
        "role": 1,
        "creditScore": 100,
        "schoolId": 1,
        "schoolName": "XX大学",
        "wechatOpenid": "wx_1234567890"
    }
}
```

### 1.5 修改个人信息

**请求**: `PUT /api/v1/user/profile`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | String | 否 | 用户昵称 |
| avatar | String | 否 | 头像地址 |
| phone | String | 否 | 手机号 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "修改成功",
    "data": {
        "userId": 1,
        "username": "李四",
        "avatar": "https://example.com/new-avatar.jpg"
    }
}
```

### 1.6 修改密码

**请求**: `PUT /api/v1/user/password`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| oldPassword | String | 是 | 原密码 |
| newPassword | String | 是 | 新密码（6-20位） |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "密码修改成功",
    "data": null
}
```

### 1.7 绑定微信

**请求**: `POST /api/v1/user/bind-wechat`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| wechatOpenid | String | 是 | 微信OpenID |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "绑定成功",
    "data": null
}
```

### 1.8 解绑微信

**请求**: `POST /api/v1/user/unbind-wechat`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "解绑成功",
    "data": null
}
```

### 1.9 获取诚信积分

**请求**: `GET /api/v1/user/credit`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "creditScore": 100,
        "records": [
            {
                "id": 1,
                "changeType": "完成订单",
                "changeValue": "+2",
                "changeTime": "2024-01-01 12:00:00"
            }
        ]
    }
}
```

---

## 二、地址模块

### 2.1 获取地址列表

**请求**: `GET /api/v1/address/list`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": [
        {
            "addressId": 1,
            "addressType": 1,
            "addressTypeName": "收货地址",
            "address": "XX大学",
            "detailAddress": "1号楼302宿舍",
            "contactPhone": "13800138000",
            "isDefault": 1,
            "remark": "宿舍"
        }
    ]
}
```

### 2.2 添加地址

**请求**: `POST /api/v1/address/add`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| addressType | Integer | 是 | 1收货地址 2取餐地址 |
| address | String | 是 | 基础地址 |
| detailAddress | String | 否 | 详细地址 |
| contactPhone | String | 否 | 联系电话 |
| isDefault | Integer | 否 | 0否 1是 |
| remark | String | 否 | 备注 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "添加成功",
    "data": {
        "addressId": 1
    }
}
```

### 2.3 修改地址

**请求**: `PUT /api/v1/address/{addressId}`

**请求头**: `Authorization: Bearer {token}`

**请求体**: 同添加地址

**成功响应**:

```json
{
    "code": 2000,
    "msg": "修改成功",
    "data": null
}
```

### 2.4 删除地址

**请求**: `DELETE /api/v1/address/{addressId}`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "删除成功",
    "data": null
}
```

### 2.5 设置默认地址

**请求**: `PUT /api/v1/address/{addressId}/default`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "设置成功",
    "data": null
}
```

---

## 三、订单模块

### 3.1 发布订单

**请求**: `POST /api/v1/order/publish`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| orderType | Integer | 是 | 1外卖取送 2代取快递 3代买商品 |
| rewardAmount | BigDecimal | 是 | 跑腿赏金 |
| tipAmount | BigDecimal | 否 | 打赏金额 |
| orderRemark | String | 否 | 订单备注 |
| expectDeliveryTime | String | 是 | 期望送达时间 |
| receiveAddressId | Long | 是 | 收货地址ID |
| pickupAddressId | Long | 是 | 取件地址ID |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "发布成功",
    "data": {
        "orderId": 1,
        "orderType": 1,
        "orderStatus": 1,
        "rewardAmount": 5.00,
        "publishDate": "2024-01-01 12:00:00"
    }
}
```

### 3.2 获取订单列表

**请求**: `GET /api/v1/order/list`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| status | Integer | 否 | 订单状态筛选 |
| page | Integer | 否 | 页码，默认1 |
| size | Integer | 否 | 每页数量，默认10 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "list": [
            {
                "orderId": 1,
                "orderType": 1,
                "orderTypeDesc": "外卖取送",
                "orderStatus": 1,
                "orderStatusDesc": "待接单",
                "rewardAmount": 5.00,
                "tipAmount": 0.00,
                "publishDate": "2024-01-01 12:00:00",
                "expectDeliveryTime": "2024-01-01 12:30:00"
            }
        ],
        "total": 100,
        "page": 1,
        "size": 10
    }
}
```

### 3.3 获取订单详情

**请求**: `GET /api/v1/order/{orderId}`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "orderId": 1,
        "orderType": 1,
        "orderTypeDesc": "外卖取送",
        "orderStatus": 1,
        "orderStatusDesc": "待接单",
        "payStatus": 2,
        "payStatusDesc": "已付款",
        "rewardAmount": 5.00,
        "tipAmount": 0.00,
        "serviceFee": 0.50,
        "actualPay": 5.50,
        "orderRemark": "请帮忙带一瓶可乐",
        "expectDeliveryTime": "2024-01-01 12:30:00",
        "publishDate": "2024-01-01 12:00:00",
        "receiveAddress": {
            "addressId": 1,
            "address": "XX大学",
            "detailAddress": "1号楼302宿舍"
        },
        "pickupAddress": {
            "addressId": 2,
            "address": "校门口菜鸟驿站",
            "detailAddress": ""
        },
        "publisher": {
            "userId": 1,
            "username": "张三",
            "phone": "13800138000"
        },
        "runner": null
    }
}
```

### 3.4 抢单

**请求**: `POST /api/v1/order/{orderId}/accept`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "抢单成功",
    "data": {
        "acceptId": 1,
        "orderId": 1,
        "acceptStatus": 1,
        "isSelected": 0
    }
}
```

### 3.5 选择骑手

**请求**: `PUT /api/v1/order/{orderId}/select`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| runnerId | Long | 是 | 骑手ID |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "选择成功",
    "data": {
        "orderId": 1,
        "orderStatus": 2,
        "runnerId": 2
    }
}
```

### 3.6 确认取件

**请求**: `PUT /api/v1/order/{orderId}/pickup`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "确认取件成功",
    "data": {
        "orderId": 1,
        "orderStatus": 3,
        "pickupTime": "2024-01-01 12:15:00"
    }
}
```

### 3.7 确认送达

**请求**: `PUT /api/v1/order/{orderId}/deliver`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "确认送达成功",
    "data": {
        "orderId": 1,
        "orderStatus": 4,
        "deliveryTime": "2024-01-01 12:25:00"
    }
}
```

### 3.8 确认完成

**请求**: `PUT /api/v1/order/{orderId}/complete`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "订单完成",
    "data": {
        "orderId": 1,
        "orderStatus": 5,
        "completeTime": "2024-01-01 12:30:00"
    }
}
```

### 3.9 取消订单

**请求**: `PUT /api/v1/order/{orderId}/cancel`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| cancelReason | String | 否 | 取消原因 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "订单已取消",
    "data": {
        "orderId": 1,
        "orderStatus": 6
    }
}
```

### 3.10 搜索订单

**请求**: `GET /api/v1/order/search`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| keyword | String | 否 | 关键词（地址、备注） |
| orderType | Integer | 否 | 订单类型 |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

**成功响应**: 同获取订单列表

---

## 四、钱包模块

### 4.1 获取钱包余额

**请求**: `GET /api/v1/wallet/balance`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "walletId": 1,
        "balance": 100.00,
        "frozenAmount": 0.00,
        "totalRecharge": 200.00,
        "totalConsume": 100.00
    }
}
```

### 4.2 充值

**请求**: `POST /api/v1/wallet/recharge`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| amount | BigDecimal | 是 | 充值金额 |
| payType | Integer | 是 | 1微信 2支付宝 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "充值成功",
    "data": {
        "walletId": 1,
        "balance": 200.00
    }
}
```

### 4.3 提现

**请求**: `POST /api/v1/wallet/withdraw`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| amount | BigDecimal | 是 | 提现金额 |
| withdrawType | Integer | 是 | 1微信 2支付宝 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "提现申请已提交",
    "data": {
        "flowId": 1,
        "amount": 50.00
    }
}
```

### 4.4 获取流水记录

**请求**: `GET /api/v1/wallet/flow`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| flowType | Integer | 否 | 流水类型筛选 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "list": [
            {
                "flowId": 1,
                "flowType": 1,
                "flowTypeDesc": "充值",
                "amount": 100.00,
                "beforeBalance": 0.00,
                "afterBalance": 100.00,
                "remark": "微信充值",
                "createTime": "2024-01-01 10:00:00"
            }
        ],
        "total": 10,
        "page": 1,
        "size": 10
    }
}
```

---

## 五、消息模块

### 5.1 发送消息

**请求**: `POST /api/v1/message/send`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| orderId | Long | 是 | 订单ID |
| msgType | Integer | 是 | 1文本 2图片 |
| msgContent | String | 否 | 消息内容（msgType=1时必填） |
| msgImg | String | 否 | 图片地址（msgType=2时必填） |
| receiverId | Long | 是 | 接收人ID |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "发送成功",
    "data": {
        "msgId": 1,
        "sendTime": "2024-01-01 12:00:00"
    }
}
```

### 5.2 获取订单消息列表

**请求**: `GET /api/v1/message/list/{orderId}`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": [
        {
            "msgId": 1,
            "msgType": 1,
            "msgContent": "您好，我已经到了",
            "msgImg": "",
            "isRead": 1,
            "sendTime": "2024-01-01 12:00:00",
            "sender": {
                "userId": 2,
                "username": "骑手李四"
            },
            "receiver": {
                "userId": 1,
                "username": "张三"
            }
        }
    ]
}
```

### 5.3 获取系统通知列表

**请求**: `GET /api/v1/notice/list`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "list": [
            {
                "noticeId": 1,
                "noticeType": 1,
                "noticeTypeDesc": "订单通知",
                "title": "订单已被接单",
                "content": "您发布的订单#12345已被骑手李四接单",
                "isRead": 0,
                "createTime": "2024-01-01 12:00:00"
            }
        ],
        "total": 5,
        "page": 1,
        "size": 10
    }
}
```

### 5.4 标记通知已读

**请求**: `PUT /api/v1/notice/{noticeId}/read`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "标记成功",
    "data": null
}
```

---

## 六、评价模块

### 6.1 发布评价

**请求**: `POST /api/v1/evaluate/add`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| orderId | Long | 是 | 订单ID |
| starRating | Integer | 是 | 1-5星 |
| commentContent | String | 否 | 评价内容 |
| evaluateImages | String | 否 | 评价图片（逗号分隔） |
| isAnonymous | Integer | 否 | 0实名 1匿名 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "评价成功",
    "data": {
        "evaluateId": 1
    }
}
```

### 6.2 骑手回复评价

**请求**: `PUT /api/v1/evaluate/{evaluateId}/reply`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| replyContent | String | 是 | 回复内容 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "回复成功",
    "data": null
}
```

### 6.3 获取骑手评价列表

**请求**: `GET /api/v1/evaluate/list/{runnerId}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "list": [
            {
                "evaluateId": 1,
                "orderId": 1,
                "starRating": 5,
                "commentContent": "服务很好，速度很快",
                "evaluateImages": "",
                "isAnonymous": 0,
                "commentDate": "2024-01-01 12:30:00",
                "replyContent": "谢谢好评",
                "replyTime": "2024-01-01 12:35:00"
            }
        ],
        "total": 10,
        "page": 1,
        "size": 10
    }
}
```

---

## 七、举报模块

### 7.1 提交举报

**请求**: `POST /api/v1/report/add`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| targetType | Integer | 是 | 1订单 2用户骑手 3评价 |
| targetId | Long | 是 | 被举报对象ID |
| reportReason | String | 是 | 举报原因 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "举报已提交",
    "data": {
        "reportId": 1,
        "handleStatus": 1
    }
}
```

### 7.2 获取举报列表

**请求**: `GET /api/v1/report/list`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": [
        {
            "reportId": 1,
            "targetType": 2,
            "targetTypeDesc": "用户骑手",
            "targetId": 3,
            "reportReason": "骑手态度恶劣",
            "handleStatus": 1,
            "handleStatusDesc": "待处理",
            "createTime": "2024-01-01 12:00:00"
        }
    ]
}
```

---

## 八、管理后台模块

### 8.1 学校管理

#### 8.1.1 获取学校列表

**请求**: `GET /api/v1/admin/school/list`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "list": [
            {
                "schoolId": 1,
                "schoolName": "XX大学",
                "campusName": "主校区",
                "schoolAddress": "XX市XX区XX路100号",
                "status": 1,
                "adminId": 100
            }
        ],
        "total": 10,
        "page": 1,
        "size": 10
    }
}
```

#### 8.1.2 添加学校

**请求**: `POST /api/v1/admin/school/add`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| schoolName | String | 是 | 学校名称 |
| campusName | String | 否 | 校区名称 |
| schoolAddress | String | 是 | 学校地址 |
| adminId | Long | 否 | 校园管理员ID |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "添加成功",
    "data": {
        "schoolId": 1
    }
}
```

#### 8.1.3 修改学校

**请求**: `PUT /api/v1/admin/school/{schoolId}`

**请求头**: `Authorization: Bearer {token}`

**请求体**: 同添加学校

**成功响应**:

```json
{
    "code": 2000,
    "msg": "修改成功",
    "data": null
}
```

#### 8.1.4 禁用/启用学校

**请求**: `PUT /api/v1/admin/school/{schoolId}/status`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| status | Integer | 是 | 1启用 2禁用 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "操作成功",
    "data": null
}
```

### 8.2 用户管理

#### 8.2.1 获取用户列表

**请求**: `GET /api/v1/admin/user/list`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| keyword | String | 否 | 用户名/手机号搜索 |
| role | Integer | 否 | 角色筛选 |
| schoolId | Long | 否 | 学校ID筛选 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "list": [
            {
                "userId": 1,
                "username": "张三",
                "loginName": "zhangsan",
                "phone": "13800138000",
                "role": 1,
                "roleDesc": "普通用户",
                "creditScore": 100,
                "accountStatus": 1,
                "accountStatusDesc": "正常",
                "schoolId": 1,
                "schoolName": "XX大学",
                "registerTime": "2024-01-01 10:00:00"
            }
        ],
        "total": 100,
        "page": 1,
        "size": 10
    }
}
```

#### 8.2.2 获取用户详情

**请求**: `GET /api/v1/admin/user/{userId}`

**请求头**: `Authorization: Bearer {token}`

**成功响应**: 同用户列表项（包含更多详情）

#### 8.2.3 冻结/解冻账号

**请求**: `PUT /api/v1/admin/user/{userId}/status`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| accountStatus | Integer | 是 | 1正常 2封禁 3冻结 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "操作成功",
    "data": null
}
```

### 8.3 订单管理

#### 8.3.1 获取订单列表

**请求**: `GET /api/v1/admin/order/list`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| orderStatus | Integer | 否 | 订单状态筛选 |
| schoolId | Long | 否 | 学校ID筛选 |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**成功响应**: 同客户端订单列表（包含更多管理字段）

#### 8.3.2 获取订单详情

**请求**: `GET /api/v1/admin/order/{orderId}`

**请求头**: `Authorization: Bearer {token}`

**成功响应**: 同客户端订单详情（包含更多管理字段）

#### 8.3.3 处理异常订单

**请求**: `PUT /api/v1/admin/order/{orderId}/handle`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| handleType | Integer | 是 | 1取消订单 2强制完成 3退款 |
| remark | String | 否 | 处理备注 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "处理成功",
    "data": null
}
```

### 8.4 举报管理

#### 8.4.1 获取举报列表

**请求**: `GET /api/v1/admin/report/list`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| handleStatus | Integer | 否 | 处理状态筛选 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "list": [
            {
                "reportId": 1,
                "reporterId": 1,
                "reporterName": "张三",
                "targetType": 2,
                "targetTypeDesc": "用户骑手",
                "targetId": 3,
                "targetName": "李四",
                "reportReason": "骑手态度恶劣",
                "handleStatus": 1,
                "handleStatusDesc": "待处理",
                "createTime": "2024-01-01 12:00:00"
            }
        ],
        "total": 10,
        "page": 1,
        "size": 10
    }
}
```

#### 8.4.2 处理举报

**请求**: `PUT /api/v1/admin/report/{reportId}/handle`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| handleStatus | Integer | 是 | 2已处理 3驳回 |
| handleResult | String | 是 | 处理结果 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "处理成功",
    "data": null
}
```

### 8.5 数据统计

#### 8.5.1 获取统计概览

**请求**: `GET /api/v1/admin/statistics/overview`

**请求头**: `Authorization: Bearer {token}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": {
        "totalUsers": 1000,
        "todayUsers": 50,
        "totalOrders": 5000,
        "todayOrders": 100,
        "totalRevenue": 50000.00,
        "todayRevenue": 1000.00,
        "orderStatusStats": [
            {"status": 1, "count": 50},
            {"status": 2, "count": 30},
            {"status": 5, "count": 4000}
        ]
    }
}
```

### 8.6 角色权限管理

#### 8.6.1 获取角色列表

**请求**: `GET /api/v1/admin/role/list`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": [
        {
            "roleId": 1,
            "roleName": "普通用户",
            "roleDesc": "普通用户权限",
            "status": 1
        }
    ]
}
```

#### 8.6.2 获取权限列表

**请求**: `GET /api/v1/admin/permission/list`

**请求头**: `Authorization: Bearer {token}`

**成功响应**:

```json
{
    "code": 2000,
    "msg": "查询成功",
    "data": [
        {
            "permId": 1,
            "permName": "发布订单",
            "permCode": "order:publish",
            "permType": 3,
            "url": "/api/v1/order/publish"
        }
    ]
}
```

#### 8.6.3 分配角色权限

**请求**: `POST /api/v1/admin/role/{roleId}/permissions`

**请求头**: `Authorization: Bearer {token}`

**请求体**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| permIds | Array | 是 | 权限ID列表 |

**成功响应**:

```json
{
    "code": 2000,
    "msg": "分配成功",
    "data": null
}
```

---

## 附录：枚举值说明

### 订单类型

| 编码 | 名称 |
| :--- | :--- |
| 1 | 外卖取送 |
| 2 | 代取快递 |
| 3 | 代买商品 |

### 订单状态

| 编码 | 名称 |
| :--- | :--- |
| 1 | 待接单 |
| 2 | 已接单 |
| 3 | 已取餐 |
| 4 | 已送达 |
| 5 | 已完成 |
| 6 | 已取消 |
| 7 | 已退款 |

### 支付状态

| 编码 | 名称 |
| :--- | :--- |
| 1 | 未付款 |
| 2 | 已付款 |
| 3 | 已退款 |
| 4 | 付款失败 |

### 支付类型

| 编码 | 名称 |
| :--- | :--- |
| 1 | 微信 |
| 2 | 支付宝 |
| 3 | 账户余额 |

**文档版本**: v1.0  
**创建日期**: 2024年  
**适用项目**: 校园跑腿系统