//package com.bookstore.core.service;
//
//import com.bookstore.core.service.CustomDistributorService;
//
//import org.apache.sling.distribution.DistributionRequest;
//import org.apache.sling.distribution.DistributionRequestType;
//import org.apache.sling.distribution.SimpleDistributionRequest;
//
//import org.apache.sling.distribution.agent.DistributionAgent;
//
//import org.osgi.service.component.annotations.Component;
//import org.osgi.service.component.annotations.Reference;
//
//@Component(service = CustomDistributorService.class)
//public class CustomDistributorServiceImpl
//        implements CustomDistributorService {
//
//    @Reference(target = "(name=publish)")
//    private DistributionAgent distributionAgent;
//
//    @Override
//    public void distribute(String path) {
//
//        try {
//
//            DistributionRequest request =
//                    new SimpleDistributionRequest(
//                            DistributionRequestType.ADD,
//                            path
//                    );
//
//            distributionAgent.execute(request);
//
//            System.out.println(
//                    "Distributed Successfully : "
//                            + path);
//
//        } catch (Exception e) {
//
//            e.printStackTrace();
//        }
//    }
//}