package com.qoder.cloudagents.forward;

import com.qoder.cloudagents.core.JsonObject;
import com.qoder.cloudagents.core.JsonObjectBuilder;
import com.qoder.cloudagents.core.JsonValue;

/** Schedule management scope for a Template's Forward managed tools. */
public final class ScheduleToolConfig extends JsonObject {
  private ScheduleToolConfig(JsonValue value) {
    super(value);
  }

  public static ScheduleToolConfig fromJson(JsonValue value) {
    return new ScheduleToolConfig(value);
  }

  public String accessScope() {
    return optionalString("access_scope");
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder extends JsonObjectBuilder<Builder> {
    private Builder() {}

    public Builder accessScope(String value) {
      return put("access_scope", value);
    }

    public ScheduleToolConfig build() {
      require("access_scope");
      return new ScheduleToolConfig(json());
    }
  }
}
