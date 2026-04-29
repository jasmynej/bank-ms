# Project Guardrails

## Overview
This document defines the core guardrails and constraints for the project. All agents and team members must adhere to these rules to ensure consistency, quality, and compliance.

---

## Guardrail 1: Microservice Architecture

### Metadata
- **ID**: GR-001
- **Scope**: Application Architecture
- **Category**: Technical Architecture, Best Practices
- **Priority**: High
- **Status**: Active
- **Owner**: Project Team
- **Effective Date**: Current
- **Version**: 1.0

### Rule Statement
Each microservice must be created as its own separate Spring Boot application.

### Rationale
- Ensures proper service isolation and independence
- Enables independent deployment and scaling
- Follows microservices architecture best practices
- Allows for technology stack flexibility per service

### Acceptance Criteria
- ✓ Each microservice has its own dedicated Spring Boot project
- ✓ Each service has its own pom.xml or build.gradle
- ✓ Each service can be built, tested, and deployed independently
- ✓ Services communicate via REST APIs or message queues (not direct method calls)

### Validation
- Check that each service directory contains its own Spring Boot main application class
- Verify separate build configurations for each service
- Confirm no direct code dependencies between services (only shared libraries allowed)

---

## Guardrail 2: Code Formatting Standards

### Metadata
- **ID**: GR-002
- **Scope**: Code Generation
- **Category**: Code Quality, Standards, Compilation
- **Priority**: Critical
- **Status**: Active
- **Owner**: Development Team
- **Effective Date**: Current
- **Version**: 1.0

### Rule Statement
Do not use HTML escape characters (< >) in code. Use actual angle brackets (<>) instead, as escape characters will cause compilation and execution failures.

### Rationale
- HTML escape sequences are not valid Java syntax
- Will cause immediate compilation failures
- Prevents runtime errors and deployment issues
- Ensures code can be directly compiled without preprocessing

### Examples

#### ❌ INCORRECT (Will Fail)
```java
List<String> items = new ArrayList<>();
Map<String, Object> data = new HashMap<>();
```

#### ✓ CORRECT
```java
List<String> items = new ArrayList<>();
Map<String, Object> data = new HashMap<>();
```

### Acceptance Criteria
- ✓ All generated code uses proper angle brackets (<>)
- ✓ No HTML escape sequences (<, >, &, etc.) in source files
- ✓ Code compiles without errors related to syntax
- ✓ Generic types are properly declared with < and >

### Validation
- Automated scan for escape sequences in .java files
- Compilation test must pass without syntax errors
- Code review checklist includes escape character verification

---

## Machine-Readable Summary

```json
{
  "guardrails": [
    {
      "id": "GR-001",
      "scope": "Application Architecture",
      "category": ["Technical Architecture", "Best Practices"],
      "rule": "Each microservice must be created as its own separate Spring Boot application",
      "priority": "High",
      "status": "Active",
      "owner": "Project Team",
      "version": "1.0",
      "enforceable": true,
      "validation_method": "structural_check"
    },
    {
      "id": "GR-002",
      "scope": "Code Generation",
      "category": ["Code Quality", "Standards", "Compilation"],
      "rule": "Do not use HTML escape characters in code. Use actual angle brackets (<>) instead",
      "priority": "Critical",
      "status": "Active",
      "owner": "Development Team",
      "version": "1.0",
      "enforceable": true,
      "validation_method": "automated_scan"
    }
  ],
  "metadata": {
    "document_version": "1.0",
    "last_updated": "Current Session",
    "total_guardrails": 2,
    "critical_count": 1,
    "high_count": 1
  }
}
```

---

## Enforcement and Compliance

### Agent Responsibilities
- All code generation agents must validate output against these guardrails before committing
- Architecture agents must verify service structure compliance
- Review agents must flag any violations for human review

### Human Review Required
- Any proposed changes to guardrails
- Exceptions or waivers to existing guardrails
- Resolution of conflicts between guardrails

### Audit Trail
- All guardrail validations are logged
- Violations are tracked and reported
- Changes to guardrails are versioned and timestamped

---

## Change Management

### Proposing Changes
1. Submit change request with rationale
2. Impact assessment by affected agents
3. Human approval required for activation
4. Version increment and changelog update

### Deprecation Process
- Guardrails are never deleted, only marked as deprecated
- Deprecated guardrails remain in history for audit purposes
- Superseding guardrails must reference deprecated ones

---

## Contact and Governance

**Document Owner**: Project Team  
**Review Frequency**: As needed  
**Approval Authority**: Project Lead / Technical Architect  
**Last Review**: Current Session  
**Next Review**: On project milestone or change request  

---

*This document is maintained by the Guardrails Agent and serves as the authoritative source for project constraints and rules.*
