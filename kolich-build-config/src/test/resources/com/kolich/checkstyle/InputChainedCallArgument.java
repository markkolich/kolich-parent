package foobar;

public final class InputChainedCallArgument {

    private static final Logger LOG = LoggerFactory.getLogger(InputChainedCallArgument.class);

    public boolean foobar(
            final String host) {
        foobar(context.getRequest().getHeader(HttpHeaders.HOST)); // violation
        foobar(HostAndPort.fromString(host).getHost().toLowerCase(Locale.ROOT)); // violation
        final Foobar foobar = new Foobar(request.getSession().getId()); // violation
        foobar(map.get(host).getPath()); // violation
        foobar(local.get().getAnswer().getCode()); // violation
        foobar(HostAndPort.fromString(host).getHost().toString()); // violation
        foobar(resource.getCost().getAmount().doubleValue()); // violation
        foobar(entry.getKey().getValue()); // violation
        foobar(path.getUser().asString()); // violation
        foobar(quota.getUsed().asLong()); // violation
        foobar(MAPPER.createObjectNode().put("path", host).put("size", 1L)); // violation
        foobar(context.getRequest().getHeader(host).orElse(host)); // violation
        // A single call, or a chain held in a local first.
        final Request request = context.getRequest();
        foobar(request.getHeader(HttpHeaders.HOST));
        // A two-call chain that starts at a type.
        foobar(Instant.now().plusSeconds(1L));
        // Builders and streams.
        foobar(new Foobar.Builder()
                .setPath(host)
                .build());
        foobar(ImmutableList.<String>builder()
                .add(host)
                .build());
        foobar(paths.stream()
                .map(path -> path.getParent().getFileName())
                .collect(ImmutableList.toImmutableList()));
        // A call on an Optional, and a value turned into a string or a number.
        foobar(client.get().getId());
        foobar(resource.getType().toString());
        foobar(resource.getCost().doubleValue());
        foobar(counter.getCount().longValue());
        // An Optional unwrapped at the end of a two-call chain.
        foobar(connection.getRemoteAddress().orElse(host));
        foobar(typer.getAttribute(host).orElseThrow());
        // Assertions and log calls.
        assertEquals(host, request.getUri().getHost());
        LOG.debug("Session expired: {}", token.getSession().getId());
        // Chains as a statement, an assignment or a return are left to the wrapping rules.
        final String id = token.getSession().getId();
        return allowedHosts.getHosts().contains(id);
    }

}
