package com.parcial.acortador.infrastructure.adapter.in.rest;

import com.parcial.acortador.domain.model.Link;
import com.parcial.acortador.domain.port.in.*;
import com.parcial.acortador.infrastructure.adapter.in.rest.dto.LinkRequest;
import com.parcial.acortador.infrastructure.adapter.in.rest.dto.LinkResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "*")
public class LinkController {

    private final CreateShortLinkPort createShortLinkPort;
    private final GetAllLinksPort getAllLinksPort;
    private final GetLinkPort getLinkPort;
    private final DeleteLinkPort deleteLinkPort;
    private final RedirectLinkPort redirectLinkPort;

    public LinkController(CreateShortLinkPort createShortLinkPort,
                          GetAllLinksPort getAllLinksPort,
                          GetLinkPort getLinkPort,
                          DeleteLinkPort deleteLinkPort,
                          RedirectLinkPort redirectLinkPort) {
        this.createShortLinkPort = createShortLinkPort;
        this.getAllLinksPort = getAllLinksPort;
        this.getLinkPort = getLinkPort;
        this.deleteLinkPort = deleteLinkPort;
        this.redirectLinkPort = redirectLinkPort;
    }

   
    @PostMapping("/api/links")
    public CompletableFuture<ResponseEntity<LinkResponse>> createLink(
            @Valid @RequestBody LinkRequest request) {

        return createShortLinkPort
                .createShortLink(request.getOriginalUrl(), request.getImageUrl(), request.getDescription())
                .thenApply(link -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(LinkResponse.fromDomain(link)));
    }


    @GetMapping("/api/links")
    public CompletableFuture<ResponseEntity<List<LinkResponse>>> getAllLinks() {
        return getAllLinksPort.getAllLinks()
                .thenApply(links -> {
                    List<LinkResponse> responses = links.stream()
                            .map(LinkResponse::fromDomain)
                            .collect(Collectors.toList());
                    return ResponseEntity.ok(responses);
                });
    }


    @GetMapping("/api/links/{code}")
    public CompletableFuture<ResponseEntity<LinkResponse>> getLinkByCode(
            @PathVariable String code) {

        return getLinkPort.getLinkByCode(code)
                .thenApply(link -> ResponseEntity.ok(LinkResponse.fromDomain(link)));
    }


    @DeleteMapping("/api/links/{code}")
    public CompletableFuture<ResponseEntity<Void>> deleteLink(
            @PathVariable String code) {

        return deleteLinkPort.deleteLink(code)
                .thenApply(v -> ResponseEntity.<Void>noContent().build());
    }


    @GetMapping("/r/{code}")
    public CompletableFuture<ResponseEntity<Void>> redirect(
            @PathVariable String code) {

        return redirectLinkPort.redirectAndCount(code)
                .thenApply(link -> ResponseEntity
                        .status(HttpStatus.FOUND)
                        .location(URI.create(link.getOriginalUrl()))
                        .<Void>build());
    }
}
