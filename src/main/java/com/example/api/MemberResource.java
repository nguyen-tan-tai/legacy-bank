package com.example.api;

import com.example.service.MemberService;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Path("/member")
@Produces(MediaType.APPLICATION_JSON)
public class MemberResource {

    @Inject
    private MemberService memberService;
    
    // Store references to consume memory (observable via jstat)
    private static final List<byte[]> memoryPool = new ArrayList<>();

    @GET
    public Response info() {
        Long userId = 1L;
        
        // Allocate memory that will be observable via jstat
        // Allocate ~50MB of heap memory
        int allocationSize = 50 * 1024 * 1024; // 50MB
        byte[] memoryBlock = new byte[allocationSize];
        
        // Fill the memory with data to ensure it's not optimized away
        for (int i = 0; i < memoryBlock.length; i += 1024) {
            memoryBlock[i] = (byte) (i % 256);
        }
        
        // Store reference to prevent garbage collection
        synchronized (memoryPool) {
            memoryPool.add(memoryBlock);
            
            // Maintain a reasonable pool size (keep last 5 allocations = ~250MB)
            if (memoryPool.size() > 5) {
                memoryPool.remove(0);
            }
        }
        
        // Random delay
        try {
            long delay = (long) (Math.random() * 2000);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // CPU intensive work
        long sum = 0;
        for (long i = 0; i < 100000000L; i++) {
            sum += Math.sqrt(i);
        }
        
        return Response.ok(memberService.getMemberInfo(userId)).build();
    }
}