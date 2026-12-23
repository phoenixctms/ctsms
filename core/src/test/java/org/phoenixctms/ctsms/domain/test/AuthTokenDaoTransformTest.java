// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
//
package org.phoenixctms.ctsms.domain.test;

import org.phoenixctms.ctsms.domain.DaoTransformTestBase;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * @see org.phoenixctms.ctsms.domain.AuthToken
*/
@Test(groups={"transform","AuthTokenDao"})
public class AuthTokenDaoTransformTest extends DaoTransformTestBase {

  /**
   * Test for method AuthTokenDao.toAuthTokenOutVO
   *
   * @see org.phoenixctms.ctsms.domain.AuthTokenDao#toAuthTokenOutVO(org.phoenixctms.ctsms.domain.AuthToken source, org.phoenixctms.ctsms.vo.AuthTokenOutVO target)
   */
  @Test
  public void testToAuthTokenOutVO() {
    Assert.fail("Test 'AuthTokenDaoTransformTest.testToAuthTokenOutVO' not implemented!");
  }

    /**
   * Test for method authTokenOutVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.AuthTokenDao#authTokenOutVOToEntity(org.phoenixctms.ctsms.vo.AuthTokenOutVO source, org.phoenixctms.ctsms.domain.AuthToken target, boolean copyIfNull)
   */
  @Test
  public void testAuthTokenOutVOToEntity() {
    Assert.fail("Test 'AuthTokenDaoTransformTest.testAuthTokenOutVOToEntity' not implemented!");
  }

}