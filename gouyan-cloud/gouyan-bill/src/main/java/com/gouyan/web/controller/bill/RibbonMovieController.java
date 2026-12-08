package com.gouyan.web.controller.bill;

import com.gouyan.common.response.ResponseResult;
import com.netflix.loadbalancer.ILoadBalancer;
import com.netflix.loadbalancer.IRule;
import com.netflix.loadbalancer.Server;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.netflix.ribbon.SpringClientFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/sysBill/ribbon")
public class RibbonMovieController extends BaseController {
    private static final String MOVIE = "gouyan-movie";
    private final RestTemplate restTemplate;
    private final SpringClientFactory clients;

    public RibbonMovieController(@Qualifier("movieRibbonRestTemplate") RestTemplate restTemplate,
                                 SpringClientFactory clients) {
        this.restTemplate = restTemplate;
        this.clients = clients;
    }

    @GetMapping("/movie/{id}")
    public ResponseResult movie(@PathVariable long id, @RequestHeader("Token") String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Token", token);
        return restTemplate.exchange("http://" + MOVIE + "/sysMovie/{id}", HttpMethod.GET,
                new HttpEntity<>(headers), ResponseResult.class, id).getBody();
    }

    @GetMapping("/instances")
    public ResponseResult instances() {
        ILoadBalancer balancer = clients.getLoadBalancer(MOVIE);
        IRule rule = clients.getInstance(MOVIE, IRule.class);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("rule", rule.getClass().getName());
        data.put("allInstances", describe(balancer.getAllServers()));
        data.put("reachableInstances", describe(balancer.getReachableServers()));
        return getResult(data);
    }

    private List<Map<String, Object>> describe(List<Server> servers) {
        return servers.stream().map(server -> {
            Map<String, Object> instance = new LinkedHashMap<>();
            instance.put("id", server.getId());
            instance.put("host", server.getHost());
            instance.put("port", server.getPort());
            return instance;
        }).collect(Collectors.toList());
    }
}
