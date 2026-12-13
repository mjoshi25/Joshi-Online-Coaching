package com.asmj.marketplace.tutor;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.asmj.marketplace.model.Role;

class TutorClassroomControllerRoleTest {
    @Test void teacherCanUseClassroom() {
        assertTrue(TutorClassroomController.isSupportedClassroomAccountRole(Role.ROLE_TEACHER));
    }

    @Test void parentAndLegacyCustomerCanUseClassroom() {
        assertTrue(TutorClassroomController.isSupportedClassroomAccountRole(Role.ROLE_PARENT));
        assertTrue(TutorClassroomController.isSupportedClassroomAccountRole(Role.ROLE_CUSTOMER));
    }

    @Test void unrelatedRolesCannotUseClassroom() {
        assertFalse(TutorClassroomController.isSupportedClassroomAccountRole(Role.ROLE_ADMIN));
        assertFalse(TutorClassroomController.isSupportedClassroomAccountRole(Role.ROLE_STUDENT));
        assertFalse(TutorClassroomController.isSupportedClassroomAccountRole(Role.ROLE_VENDOR));
    }
}
