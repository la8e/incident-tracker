package com.itrack.incidenttracker;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.fail;

class BrokenTest {
  @Test
  void ciFailureTest() {
    fail("a failure to verify CI works");
  }
}
