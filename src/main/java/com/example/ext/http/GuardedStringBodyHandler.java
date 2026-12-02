package com.example.ext.http;

import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Flow;

import com.example.ext.http.ApiClient.ApiResponseSizeException;

/**
 * A body handler that enforces a maximum response size limit to prevent memory
 * exhaustion from oversized HTTP responses.
 */
public class GuardedStringBodyHandler implements HttpResponse.BodyHandler<String> {
    private final int maxResponseSize;

    public GuardedStringBodyHandler(int maxResponseSize) {
        this.maxResponseSize = maxResponseSize;
    }

    @Override
    public HttpResponse.BodySubscriber<String> apply(HttpResponse.ResponseInfo responseInfo) {
        HttpResponse.BodySubscriber<String> delegate = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
                .apply(responseInfo);

        return new HttpResponse.BodySubscriber<String>() {
            private long totalBytesRead = 0;

            @Override
            public void onSubscribe(Flow.Subscription subscription) {
                delegate.onSubscribe(subscription);
            }

            @Override
            public void onNext(List<ByteBuffer> item) {
                for (ByteBuffer buffer : item) {
                    totalBytesRead += buffer.remaining();
                    if (totalBytesRead > maxResponseSize) {
                        throw new ApiResponseSizeException(
                                "Response size exceeds the maximum allowed size of " + maxResponseSize + " bytes");
                    }
                }
                delegate.onNext(item);
            }

            @Override
            public void onError(Throwable throwable) {
                delegate.onError(throwable);
            }

            @Override
            public void onComplete() {
                delegate.onComplete();
            }

            @Override
            public java.util.concurrent.CompletionStage<String> getBody() {
                return delegate.getBody();
            }
        };
    }
}
