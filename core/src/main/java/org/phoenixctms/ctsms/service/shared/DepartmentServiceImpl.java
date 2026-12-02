// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
/**
 * This is only generated once! It will never be overwritten.
 * You can (and have to!) safely modify it by hand.
 * TEMPLATE:    SpringServiceImpl.vsl in andromda-spring cartridge
 * MODEL CLASS: AndroMDAModel::ctsms::org.phoenixctms.ctsms::service::shared::DepartmentService
 * STEREOTYPE:  Service
 */
package org.phoenixctms.ctsms.service.shared;

import java.util.Collection;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.CourseOutVO;
import org.phoenixctms.ctsms.vo.DepartmentAssociationCountsVO;
import org.phoenixctms.ctsms.vo.DepartmentInVO;
import org.phoenixctms.ctsms.vo.DepartmentNameL10nKeyUsageVO;
import org.phoenixctms.ctsms.vo.DepartmentOutVO;
import org.phoenixctms.ctsms.vo.DepartmentProbandVO;
import org.phoenixctms.ctsms.vo.InventoryOutVO;
import org.phoenixctms.ctsms.vo.L10nMissingKeyVO;
import org.phoenixctms.ctsms.vo.L10nTextInVO;
import org.phoenixctms.ctsms.vo.L10nTextOutVO;
import org.phoenixctms.ctsms.vo.MassMailOutVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.vo.PasswordPolicyVO;
import org.phoenixctms.ctsms.vo.StaffOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;

/**
 * @see org.phoenixctms.ctsms.service.shared.DepartmentService
 */
public class DepartmentServiceImpl
    extends DepartmentServiceBase
{

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#addDepartment(AuthenticationVO, DepartmentInVO, String)
     */
    @Override
    protected  DepartmentOutVO handleAddDepartment(AuthenticationVO auth, DepartmentInVO newDepartment, String plainNewDepartmentPassword)
        throws Exception
    {
        // TODO implement protected  DepartmentOutVO handleAddDepartment(AuthenticationVO auth, DepartmentInVO newDepartment, String plainNewDepartmentPassword)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleAddDepartment(AuthenticationVO auth, DepartmentInVO newDepartment, String plainNewDepartmentPassword) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#updateDepartment(AuthenticationVO, DepartmentInVO)
     */
    @Override
    protected  DepartmentOutVO handleUpdateDepartment(AuthenticationVO auth, DepartmentInVO modifiedDepartment)
        throws Exception
    {
        // TODO implement protected  DepartmentOutVO handleUpdateDepartment(AuthenticationVO auth, DepartmentInVO modifiedDepartment)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleUpdateDepartment(AuthenticationVO auth, DepartmentInVO modifiedDepartment) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#deleteDepartment(AuthenticationVO, Long)
     */
    @Override
    protected  DepartmentOutVO handleDeleteDepartment(AuthenticationVO auth, Long departmentId)
        throws Exception
    {
        // TODO implement protected  DepartmentOutVO handleDeleteDepartment(AuthenticationVO auth, Long departmentId)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleDeleteDepartment(AuthenticationVO auth, Long departmentId) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartment(AuthenticationVO, Long)
     */
    @Override
    protected  DepartmentOutVO handleGetDepartment(AuthenticationVO auth, Long departmentId)
        throws Exception
    {
        // TODO implement protected  DepartmentOutVO handleGetDepartment(AuthenticationVO auth, Long departmentId)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartment(AuthenticationVO auth, Long departmentId) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<DepartmentOutVO> handleGetDepartmentList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<DepartmentOutVO> handleGetDepartmentList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#changeDepartmentPassword(AuthenticationVO, Long, String, String)
     */
    @Override
    protected  DepartmentOutVO handleChangeDepartmentPassword(AuthenticationVO auth, Long departmentId, String plainNewDepartmentPassword, String plainOldDepartmentPassword)
        throws Exception
    {
        // TODO implement protected  DepartmentOutVO handleChangeDepartmentPassword(AuthenticationVO auth, Long departmentId, String plainNewDepartmentPassword, String plainOldDepartmentPassword)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleChangeDepartmentPassword(AuthenticationVO auth, Long departmentId, String plainNewDepartmentPassword, String plainOldDepartmentPassword) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentPasswordPolicy(AuthenticationVO)
     */
    @Override
    protected  PasswordPolicyVO handleGetDepartmentPasswordPolicy(AuthenticationVO auth)
        throws Exception
    {
        // TODO implement protected  PasswordPolicyVO handleGetDepartmentPasswordPolicy(AuthenticationVO auth)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentPasswordPolicy(AuthenticationVO auth) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentNameL10nKeyUsages(AuthenticationVO, Long)
     */
    @Override
    protected  Collection<DepartmentNameL10nKeyUsageVO> handleGetDepartmentNameL10nKeyUsages(AuthenticationVO auth, Long departmentId)
        throws Exception
    {
        // TODO implement protected  Collection<DepartmentNameL10nKeyUsageVO> handleGetDepartmentNameL10nKeyUsages(AuthenticationVO auth, Long departmentId)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentNameL10nKeyUsages(AuthenticationVO auth, Long departmentId) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentL10nText(AuthenticationVO, String)
     */
    @Override
    protected  L10nTextOutVO handleGetDepartmentL10nText(AuthenticationVO auth, String locale)
        throws Exception
    {
        // TODO implement protected  L10nTextOutVO handleGetDepartmentL10nText(AuthenticationVO auth, String locale)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentL10nText(AuthenticationVO auth, String locale) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#setDepartmentL10nText(AuthenticationVO, L10nTextInVO)
     */
    @Override
    protected  L10nTextOutVO handleSetDepartmentL10nText(AuthenticationVO auth, L10nTextInVO l10nText)
        throws Exception
    {
        // TODO implement protected  L10nTextOutVO handleSetDepartmentL10nText(AuthenticationVO auth, L10nTextInVO l10nText)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleSetDepartmentL10nText(AuthenticationVO auth, L10nTextInVO l10nText) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentL10nMissingKeys(AuthenticationVO, Long, String)
     */
    @Override
    protected  Collection<L10nMissingKeyVO> handleGetDepartmentL10nMissingKeys(AuthenticationVO auth, Long departmentId, String locale)
        throws Exception
    {
        // TODO implement protected  Collection<L10nMissingKeyVO> handleGetDepartmentL10nMissingKeys(AuthenticationVO auth, Long departmentId, String locale)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentL10nMissingKeys(AuthenticationVO auth, Long departmentId, String locale) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentAssociationCounts(AuthenticationVO, Long)
     */
    @Override
    protected  DepartmentAssociationCountsVO handleGetDepartmentAssociationCounts(AuthenticationVO auth, Long departmentId)
        throws Exception
    {
        // TODO implement protected  DepartmentAssociationCountsVO handleGetDepartmentAssociationCounts(AuthenticationVO auth, Long departmentId)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentAssociationCounts(AuthenticationVO auth, Long departmentId) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentUserList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<UserOutVO> handleGetDepartmentUserList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<UserOutVO> handleGetDepartmentUserList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentUserList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentStaffList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<StaffOutVO> handleGetDepartmentStaffList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<StaffOutVO> handleGetDepartmentStaffList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentStaffList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentInventoryList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<InventoryOutVO> handleGetDepartmentInventoryList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<InventoryOutVO> handleGetDepartmentInventoryList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentInventoryList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentCourseList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<CourseOutVO> handleGetDepartmentCourseList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<CourseOutVO> handleGetDepartmentCourseList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentCourseList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentTrialList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<TrialOutVO> handleGetDepartmentTrialList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<TrialOutVO> handleGetDepartmentTrialList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentTrialList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentProbandList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<DepartmentProbandVO> handleGetDepartmentProbandList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<DepartmentProbandVO> handleGetDepartmentProbandList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentProbandList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

    /**
     * @see org.phoenixctms.ctsms.service.shared.DepartmentService#getDepartmentMassMailList(AuthenticationVO, Long, PSFVO)
     */
    @Override
    protected  Collection<MassMailOutVO> handleGetDepartmentMassMailList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throws Exception
    {
        // TODO implement protected  Collection<MassMailOutVO> handleGetDepartmentMassMailList(AuthenticationVO auth, Long departmentId, PSFVO psf)
        throw new UnsupportedOperationException("org.phoenixctms.ctsms.service.shared.DepartmentService.handleGetDepartmentMassMailList(AuthenticationVO auth, Long departmentId, PSFVO psf) Not implemented!");
    }

}