import React, {FC, useCallback, useEffect, useState} from 'react';
import {dispatchToProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogContentText,
    DialogTitle,
    IconButton,
    MenuItem,
    Paper,
    Select,
    Table,
    TableBody,
    TableCell,
    TableFooter,
    TableHead,
    TablePagination,
    TableRow

} from "@material-ui/core";

import { Dropdown } from 'react-bootstrap'
import {AllUsersOrder, RegisterForm} from "../../../http/httpTypes";
import {deleteUser, getUsers, promoteUser} from "../../../http/http";
import {MdDelete, MdSecurity, } from 'react-icons/md'
import './AllUsers.css'
import AutoSnackbar, {AutoSnackbarProps} from "../../../utils/AutoSnackbar";
import {RouteComponentProps, withRouter} from "react-router";
import {GoTriangleDown, GoSearch} from "react-icons/go";
import {GiArrowCursor} from "react-icons/gi";

import TextField from "@material-ui/core/TextField";
import Modal from "@material-ui/core/Modal";
import Fade from "@material-ui/core/Fade";

interface IProps extends StateProps, RouteComponentProps<any> {
}

interface DeleteDialog {
    open: boolean
    index: number
}

interface PromoteDialog extends DeleteDialog {
    newRole: number
}

const AllUsers: FC<IProps> = (props) => {

    const [isTimeout, setIsTimeout] = useState<boolean>(false)
    const [rows, setRows] = useState<RegisterForm[]>([])
    const [nElements, setNElements] = useState<number>(10)
    const [page, setPage] = useState<number>(0)
    const [total, setTotal] = useState<number>(0)
    const [deleteDialog, setDeleteDialog] = useState<DeleteDialog>({open: false, index: -1})
    const [searchDialog, setSearchDialog] = useState<boolean>(false)
    const [promoteDialog, setPromoteDialog] = useState<PromoteDialog>({open: false, index: -1, newRole: -1})
    const [change, setChange] = useState<boolean>(false)
    const [order, setOrder] = useState<AllUsersOrder>({by:'', value:'', order:''})
    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        open: false,
        timeout: 3000,
        type: "success",
        message: ''
    })

    const snackbarCallbackFunction = useCallback(
        () => {
            setSnackbar({...snackbar, open: false})
        }, [snackbar]
    )

    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setNElements(parseInt(event.target.value, 10))
    }

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    const closeDeleteDialog = (feedback: boolean) => {
        if (feedback) {
            setIsTimeout(true)
            setTimeout(() => setIsTimeout(false), 3000)
            deleteUser(props.token, rows[deleteDialog.index].username, props.idiom.idiom).then(
                response => {
                    setChange(!change)
                    setSnackbar({...snackbar, type: "success", open: true, message: props.idiom.allUsers.deleted})
                },
                err => {
                    setSnackbar({...snackbar, type: "error", open: true, message: props.idiom.allUsers.error})
                }
            )
        }
        setDeleteDialog({index: -1, open: false})
    }

    const closePromoteDialog = (feedback: boolean) => {
        if (feedback) {
            setIsTimeout(true)
            setTimeout(() => setIsTimeout(false), 3000)
            promoteUser(props.token, rows[promoteDialog.index].username, promoteDialog.newRole, props.idiom.idiom).then(
                response => {
                    setChange(!change)
                    setSnackbar({...snackbar, type: "success", open: true, message: props.idiom.allUsers.promoted})
                },
                err => {
                    setSnackbar({...snackbar, type: "error", open: true, message: props.idiom.allUsers.error})
                }
            )
        }
        setPromoteDialog({open: false, index: -1, newRole: -1})
    }

    const changeSelect = (event: React.ChangeEvent<{ value: unknown }>) => {
        setPromoteDialog({...promoteDialog, newRole: event.target.value as number})
    }

    const closeSearchDialog = (feedback: boolean) => {
        if (feedback && props.token !== '') {
            setIsTimeout(true)
            setTimeout(() => setIsTimeout(false), 3000)
            setSearchDialog(false)

            reorder()

        }
    }

    const searchHandler = (event: any) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id

        if(event.currentTarget.value !== '') {
            setOrder({order: 'username', by: 'name', value: event.currentTarget.value})
            console.log(order)
        }
    }


    const getRole = (role: number) => {
        switch (role) {
            case 1:
            case 0:
                return "DEFAULT"
            case 2:
                return "Premium"
            case 3:
                return "Backoffice"
            case 4:
                return "Superuser"
        }
    }

    useEffect(() => {
        if (props.token !== '')
            getUsers(props.token, page, nElements,order, props.idiom.idiom).then(
                response => {
                    setRows(response.data.content)
                    setTotal(response.data.total)
                }
            )
    }, [page, props.token, change, nElements, order])


    const reorder = () => {
        if (props.token !== '')
            getUsers(props.token, page, nElements,order, props.idiom.idiom).then(
                response => {
                    setRows(response.data.content)
                    setTotal(response.data.total)
                }
            )
    }

    const orderHandler = (event: any, neworder:string, newby:string, newvalue:string) => {
        setOrder({by: newby, value: newvalue, order: neworder})
        console.log(order)
        reorder()
    }



    return (
        <div>
            <div className = "search-wrapper">
             <IconButton disabled={isTimeout}>
                <GoSearch className='search-icon' onClick={() => setSearchDialog(true)}/>
             </IconButton>
                <Dialog open={searchDialog} keepMounted onClose={() => closeSearchDialog(false)}>
                    <DialogTitle>Procurar um Utilizador</ DialogTitle>
                        <DialogContent>
                            <TextField id='user' label="insira o utilizador" onChange={(event: any) => searchHandler(event)}></TextField>
                    </DialogContent>
                    <DialogActions>
                           <Button variant="contained" style={{backgroundColor: "#3e8e41"}}
                            onClick={() => closeSearchDialog(true)}>Procurar</Button>
                     </DialogActions>
            </Dialog>
        </div>
        <Paper className='wrapper-all-users'>
            <Table stickyHeader>
                <TableHead>
                    <TableRow className='table-users-head-cells-wrapper'>
                        <TableCell style={{minWidth: '96px'}}>{props.idiom.allUsers.actions}</TableCell>
                        <TableCell >
                            <Button className='click-cell'
                                    onClick={(event: any) => orderHandler(event, 'name', '', '')}>
                                    {props.idiom.allUsers.username}<GoTriangleDown /><GiArrowCursor/>
                            </Button>


                        </TableCell>
                        <TableCell>
                            <Button className='click-cell'
                                    onClick={(event: any) => orderHandler(event, 'role', '', '')}>
                                {props.idiom.allUsers.role}<GoTriangleDown /><GiArrowCursor/>
                            </Button>
                        </TableCell>
                        <TableCell>{props.idiom.allUsers.email}</TableCell>
                        <TableCell>{props.idiom.allUsers.dateOfBirth}</TableCell>
                        <TableCell>{props.idiom.allUsers.city}</TableCell>
                        <TableCell>{props.idiom.allUsers.district}</TableCell>
                        <TableCell>{props.idiom.allUsers.cellPhone}</TableCell>
                        <TableCell>{props.idiom.allUsers.phone}</TableCell>
                        <TableCell>{props.idiom.allUsers.address}</TableCell>
                    </TableRow>
                </TableHead>
                <TableBody>
                    {rows.map((row, index) => (
                        <TableRow className='general-users-table-cell-wrapper'>
                            <TableCell className='users-flex-wrapper'>
                                <IconButton disabled={props.role < row.role || isTimeout}>
                                    <MdDelete onClick={() => setDeleteDialog({index: index, open: true})}/>
                                </IconButton>
                                <IconButton disabled={props.role < row.role || isTimeout}>
                                    <MdSecurity onClick={() => setPromoteDialog({
                                        index: index,
                                        open: true,
                                        newRole: row.role
                                    })}/>
                                </IconButton>
                            </TableCell>
                            <TableCell>{row.username}</TableCell>
                            <TableCell>{getRole(row.role)}</TableCell>
                            <TableCell>{row.email}</TableCell>
                            <TableCell>{row.dateOfBirth}</TableCell>
                            <TableCell>{row.city}</TableCell>
                            <TableCell>{row.district}</TableCell>
                            <TableCell>{row.cellPhone}</TableCell>
                            <TableCell>{row.phone}</TableCell>
                            <TableCell>{row.address}</TableCell>
                        </TableRow>
                    ))}
                </TableBody>
                <TableFooter>
                    <TableRow>
                        <TablePagination onChangePage={changePage} count={total}
                                         rowsPerPageOptions={[10, 20, 50]} rowsPerPage={nElements} page={page}
                                         labelRowsPerPage={props.idiom.allUsers.usersPerPage}
                                         onChangeRowsPerPage={changePageSize}
                                         className='table-users-head-cells-wrapper'/>

                    </TableRow>

                </TableFooter>
            </Table>
            <Dialog open={deleteDialog.open} keepMounted onClose={() => closeDeleteDialog(false)}>
                <DialogTitle>{props.idiom.allUsers.areYouSure}</DialogTitle>
                <DialogContent>
                    <DialogContentText>{props.idiom.allUsers.areYouSureText}</DialogContentText>
                </DialogContent>
                <DialogActions>
                    <Button variant="contained" color="secondary"
                            onClick={() => closeDeleteDialog(true)}>{props.idiom.allUsers.yes}</Button>
                    <Button variant="contained" color="primary"
                            onClick={() => closeDeleteDialog(false)}>{props.idiom.allUsers.no}</Button>
                </DialogActions>
            </Dialog>
            <Dialog open={promoteDialog.open} keepMounted onClose={() => closePromoteDialog(false)}>
                <DialogTitle>{props.idiom.allUsers.promote}</DialogTitle>
                <DialogContent>
                    <DialogContentText>{props.idiom.allUsers.promoteText}</DialogContentText>
                    <Select onChange={changeSelect} value={promoteDialog.newRole}>
                        <MenuItem value={1}>{getRole(1)}</MenuItem>
                        <MenuItem value={2}>{getRole(2)}</MenuItem>
                        <MenuItem value={3}>{getRole(3)}</MenuItem>
                        <MenuItem value={4}>{getRole(4)}</MenuItem>
                    </Select>
                </DialogContent>
                <DialogActions>
                    <Button variant="contained" color="primary"
                            onClick={() => closePromoteDialog(true)}>{props.idiom.allUsers.confirm}</Button>
                    <Button variant="contained" color="primary"
                            onClick={() => closePromoteDialog(false)}>{props.idiom.allUsers.cancel}</Button>
                </DialogActions>
            </Dialog>
            <AutoSnackbar callback={snackbarCallbackFunction} {...snackbar}/>
        </Paper>
        </div>
    )
}

export default connect(stateToProps, dispatchToProps)(withRouter(AllUsers));
