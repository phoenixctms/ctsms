// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
//
package org.phoenixctms.ctsms.domain.test;

import org.phoenixctms.ctsms.domain.DaoTransformTestBase;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * @see org.phoenixctms.ctsms.domain.L10nText
*/
@Test(groups={"transform","L10nTextDao"})
public class L10nTextDaoTransformTest extends DaoTransformTestBase {

  /**
   * Test for method L10nTextDao.toL10nTextInVO
   *
   * @see org.phoenixctms.ctsms.domain.L10nTextDao#toL10nTextInVO(org.phoenixctms.ctsms.domain.L10nText source, org.phoenixctms.ctsms.vo.L10nTextInVO target)
   */
  @Test
  public void testToL10nTextInVO() {
    Assert.fail("Test 'L10nTextDaoTransformTest.testToL10nTextInVO' not implemented!");
  }

    /**
   * Test for method l10nTextInVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.L10nTextDao#l10nTextInVOToEntity(org.phoenixctms.ctsms.vo.L10nTextInVO source, org.phoenixctms.ctsms.domain.L10nText target, boolean copyIfNull)
   */
  @Test
  public void testL10nTextInVOToEntity() {
    Assert.fail("Test 'L10nTextDaoTransformTest.testL10nTextInVOToEntity' not implemented!");
  }

  /**
   * Test for method L10nTextDao.toL10nTextOutVO
   *
   * @see org.phoenixctms.ctsms.domain.L10nTextDao#toL10nTextOutVO(org.phoenixctms.ctsms.domain.L10nText source, org.phoenixctms.ctsms.vo.L10nTextOutVO target)
   */
  @Test
  public void testToL10nTextOutVO() {
    Assert.fail("Test 'L10nTextDaoTransformTest.testToL10nTextOutVO' not implemented!");
  }

    /**
   * Test for method l10nTextOutVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.L10nTextDao#l10nTextOutVOToEntity(org.phoenixctms.ctsms.vo.L10nTextOutVO source, org.phoenixctms.ctsms.domain.L10nText target, boolean copyIfNull)
   */
  @Test
  public void testL10nTextOutVOToEntity() {
    Assert.fail("Test 'L10nTextDaoTransformTest.testL10nTextOutVOToEntity' not implemented!");
  }

}