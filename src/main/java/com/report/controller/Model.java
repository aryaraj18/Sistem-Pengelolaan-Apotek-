package com.report.controller;

import com.report.dto.*;
import com.report.generator.*;
import com.report.service.*;
import java.util.*;
/** Adapter tampilan CONSOLE; bukan org.springframework.ui.Model. */
public class Model {
    private final Map<String, Object> attributes = new LinkedHashMap<>();
    public void addAttribute(String name, Object value) { attributes.put(name, value); }
    public Map<String, Object> attributes() { return Collections.unmodifiableMap(attributes); }
}
