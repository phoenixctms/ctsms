// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
//
package org.phoenixctms.ctsms.domain.test;

import org.phoenixctms.ctsms.domain.DaoTransformTestBase;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * @see org.phoenixctms.ctsms.domain.SignupInstance
*/
@Test(groups={"transform","SignupInstanceDao"})
public class SignupInstanceDaoTransformTest extends DaoTransformTestBase {

  /**
   * Test for method SignupInstanceDao.toSignupInstanceInVO
   *
   * @see org.phoenixctms.ctsms.domain.SignupInstanceDao#toSignupInstanceInVO(org.phoenixctms.ctsms.domain.SignupInstance source, org.phoenixctms.ctsms.vo.SignupInstanceInVO target)
   */
  @Test
  public void testToSignupInstanceInVO() {
    Assert.fail("Test 'SignupInstanceDaoTransformTest.testToSignupInstanceInVO' not implemented!");
  }

    /**
   * Test for method signupInstanceInVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.SignupInstanceDao#signupInstanceInVOToEntity(org.phoenixctms.ctsms.vo.SignupInstanceInVO source, org.phoenixctms.ctsms.domain.SignupInstance target, boolean copyIfNull)
   */
  @Test
  public void testSignupInstanceInVOToEntity() {
    Assert.fail("Test 'SignupInstanceDaoTransformTest.testSignupInstanceInVOToEntity' not implemented!");
  }

  /**
   * Test for method SignupInstanceDao.toSignupInstanceOutVO
   *
   * @see org.phoenixctms.ctsms.domain.SignupInstanceDao#toSignupInstanceOutVO(org.phoenixctms.ctsms.domain.SignupInstance source, org.phoenixctms.ctsms.vo.SignupInstanceOutVO target)
   */
  @Test
  public void testToSignupInstanceOutVO() {
    Assert.fail("Test 'SignupInstanceDaoTransformTest.testToSignupInstanceOutVO' not implemented!");
  }

    /**
   * Test for method signupInstanceOutVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.SignupInstanceDao#signupInstanceOutVOToEntity(org.phoenixctms.ctsms.vo.SignupInstanceOutVO source, org.phoenixctms.ctsms.domain.SignupInstance target, boolean copyIfNull)
   */
  @Test
  public void testSignupInstanceOutVOToEntity() {
    Assert.fail("Test 'SignupInstanceDaoTransformTest.testSignupInstanceOutVOToEntity' not implemented!");
  }

}