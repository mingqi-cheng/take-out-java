package com.cmq.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePayRequest;
import com.alipay.api.response.AlipayTradePayResponse;
import com.alipay.api.domain.AlipayTradePayModel;
import com.cmq.config.AlipayConfig;
import com.cmq.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 支付宝当面付服务
 * 
 * 提供支付宝当面付（条码支付）功能，支持商家通过扫描用户付款码完成支付
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayFaceToFaceService {
    
    private final AlipayConfig alipayConfig;
    private final OrderService orderService;
    
    /**
     * 当面付条码支付
     * 
     * @param order 订单信息
     * @param authCode 用户付款码
     * @return 支付结果
     * @throws AlipayApiException 支付宝API异常
     */
    public AlipayTradePayResponse pay(Order order, String authCode) throws AlipayApiException {
        log.info("开始处理当面付条码支付，订单号: {}, 付款码: {}", order.getOrderNo(), authCode);
        
        try {
            // 创建AlipayClient
            AlipayClient alipayClient = new DefaultAlipayClient(
                    alipayConfig.getGatewayUrl(),
                    alipayConfig.getAppId(),
                    alipayConfig.getMerchantPrivateKey(),
                    "json",
                    alipayConfig.getCharset(),
                    alipayConfig.getAlipayPublicKey(),
                    alipayConfig.getSignType());
            
            // 创建API对应的request
            AlipayTradePayRequest request = new AlipayTradePayRequest();
            AlipayTradePayModel model = new AlipayTradePayModel();
            
            // 设置商户订单号
            model.setOutTradeNo(order.getOrderNo());
            
            // 设置订单总金额
            model.setTotalAmount(order.getTotalAmount().toString());
            
            // 设置订单标题
            model.setSubject("订单-" + order.getOrderNo());
            
            // 设置支付授权码
            model.setAuthCode(authCode);
            
            // 设置支付场景
            model.setScene("bar_code");
            
            // 设置产品码
            model.setProductCode("FACE_TO_FACE_PAYMENT");
            
            // 设置商户门店编号（可根据实际业务设置）
            model.setStoreId("STORE_001");
            
            request.setBizModel(model);
            
            log.info("调用支付宝当面付接口，订单号: {}, 金额: {}", order.getOrderNo(), order.getTotalAmount());
            
            // 执行API调用
            AlipayTradePayResponse response = alipayClient.execute(request);
            
            log.info("支付宝当面付接口调用完成，订单号: {}, 返回码: {}, 返回信息: {}", 
                     order.getOrderNo(), response.getCode(), response.getMsg());
            
            // 根据返回码处理不同情况
            handlePaymentResponse(order, response);
            
            return response;
        } catch (AlipayApiException e) {
            log.error("支付宝当面付API调用异常，订单号: {}", order.getOrderNo(), e);
            throw e;
        } catch (Exception e) {
            log.error("处理当面付支付时发生未知异常，订单号: {}", order.getOrderNo(), e);
            throw new AlipayApiException("处理当面付支付时发生异常: " + e.getMessage());
        }
    }
    
    /**
     * 处理支付响应结果
     * 
     * @param order 订单信息
     * @param response 支付宝响应
     */
    private void handlePaymentResponse(Order order, AlipayTradePayResponse response) {
        String code = response.getCode();
        
        switch (code) {
            case "10000":
                // 支付成功，但需要进一步确认交易状态
                log.info("当面付请求成功，订单号: {}", order.getOrderNo());
                // 需要通过查询接口或异步通知确认最终交易状态
                break;
                
            case "40004":
                // 支付失败
                log.warn("当面付支付失败，订单号: {}, 错误信息: {}", order.getOrderNo(), response.getMsg());
                log.warn("显示给用户的信息: {}", response.getSubMsg());
                break;
                
            case "10003":
                // 等待用户付款
                log.info("等待用户付款，订单号: {}", order.getOrderNo());
                // 建议发起轮询流程，等待5秒后调用查询接口
                break;
                
            case "20000":
                // 未知异常
                log.error("当面付未知异常，订单号: {}, 错误信息: {}", order.getOrderNo(), response.getMsg());
                break;
                
            default:
                log.warn("当面付返回未知状态码，订单号: {}, 状态码: {}, 错误信息: {}", 
                         order.getOrderNo(), code, response.getMsg());
                break;
        }
    }
}