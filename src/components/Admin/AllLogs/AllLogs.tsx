import React, {FC, useCallback, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {AllUsersOrder, Log} from "../../../http/httpTypes";
import {getLogs, oldLogs} from "../../../http/http";
import './AllLogs.css'
import {
    Button,
    Dialog, DialogActions, DialogContent, DialogTitle,
    IconButton,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableFooter,
    TableHead,
    TablePagination,
    TableRow
} from "@material-ui/core";
import {GoSearch, GoTriangleDown} from "react-icons/go";
import TextField from "@material-ui/core/TextField";
import {GiArrowCursor} from "react-icons/gi";
import TablePaginationActions from "../../../utils/Utils";
import AreYouSure from "../../../utils/AreYouSure";

interface IProps extends StateProps {
    display: boolean
}

const AllLogs: FC<IProps> = (props) => {

    const [rows, setRows] = useState<Log[]>([])
    const [page, setPage] = useState<number>(0)
    const [nElements, setNElements] = useState<number>(10)
    const [total, setTotal] = useState<number>(0)
    const [searchDialog, setSearchDialog] = useState<boolean>(false)
    const [order, setOrder] = useState<AllUsersOrder>({by: '', value: '', order: ''})
    const [display, setDisplay] = useState<boolean>(props.display)

    useEffect(() => {
        setDisplay(props.display)
    }, [props.display])

    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setNElements(parseInt(event.target.value, 10))
    }

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    const closeSearchDialog = (feedback: boolean) => {
        if (props.token !== '') {
            setSearchDialog(false)
        }
    }

    const searchHandler = (event: any) => {
        if (event.currentTarget.value !== '') {
            setOrder({order: '', by: 'username', value: event.currentTarget.value})
        }
    }

    const orderHandler = (event: any) => {
        setOrder({by: '', value: '', order: 'username'})
    }


    useEffect(() => {
        if (props.token !== '' && display)
            getLogs(props.token, page, nElements, order, props.idiom.idiom).then(
                response => {
                    setRows(response.data.content)
                    setTotal(response.data.total)
                }
            )
    }, [page, props.token, nElements, order, display])

    const downloadPdf = () => {
        oldLogs(props.token).then(
            response => {
                let a = document.createElement('a')
                a.href = response.data
                a.click()
            },
            err => {
                console.log(err)
            }
        )
    }

    return (
        <div>
            <div className="search-wrapper">
                <IconButton style={{outline: 'none'}}>
                    <GoSearch className='search-icon' onClick={() => setSearchDialog(true)}/>
                </IconButton>
                <Button className='old-button-wrapper' onClick={downloadPdf}>{props.idiom.allLogs.olderLogs}</Button>
                <Dialog open={searchDialog} keepMounted onClose={() => closeSearchDialog(false)}>
                    <DialogTitle>{props.idiom.allLogs.searchUser}</ DialogTitle>
                    <DialogContent>
                        <TextField id='user' label="insira o utilizador"
                                   onChange={(event: any) => searchHandler(event)}>
                            {props.idiom.allLogs.nameSearch}
                        </TextField>
                    </DialogContent>
                    <DialogActions>
                        <Button variant="contained" style={{backgroundColor: "#3e8e41"}}
                                onClick={() => closeSearchDialog(true)}>{props.idiom.allLogs.search}</Button>
                    </DialogActions>
                </Dialog>
            </div>
            <Paper className='wrapper-all-logs'>
                <Table stickyHeader>
                    <TableHead>
                        <TableRow className='table-head-cells-wrapper'>
                            <TableCell style={{width: '15%'}}>
                                <Button className='click-cell'
                                        onClick={(event: any) => orderHandler(event)}>
                                    {props.idiom.allUsers.username}<GoTriangleDown/><GiArrowCursor/>
                                </Button>
                            </TableCell>
                            <TableCell>{props.idiom.allLogs.ip}</TableCell>
                            <TableCell>{props.idiom.allLogs.latlong}</TableCell>
                            <TableCell>{props.idiom.allLogs.city}</TableCell>
                            <TableCell>{props.idiom.allLogs.country}</TableCell>
                            <TableCell>{props.idiom.allLogs.instant}</TableCell>
                            <TableCell>{props.idiom.allLogs.type}</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>

                        {rows !== undefined ?
                            <>
                                {rows.map((row) => (
                                    <TableRow className='general-table-cell-wrapper'>
                                        <TableCell>{row.username}</TableCell>
                                        <TableCell>{row.ip}</TableCell>
                                        <TableCell>{row.loginLatLon}</TableCell>
                                        <TableCell>{row.city}</TableCell>
                                        <TableCell>{row.country}</TableCell>
                                        <TableCell>{new Date(row.loginInstant).toLocaleString()}</TableCell>
                                        <TableCell>{row.type}</TableCell>
                                    </TableRow>
                                ))}
                            </>
                            : null}
                    </TableBody>
                    <TableFooter>
                        <TableRow className='table-head-cells-wrapper'>
                            <TablePagination onChangePage={changePage} count={total} rowsPerPage={nElements} page={page}
                                             rowsPerPageOptions={[10, 20, 25]} onChangeRowsPerPage={changePageSize}
                                             labelRowsPerPage={props.idiom.allLogs.rowsPerPage} colSpan={7}
                                             ActionsComponent={TablePaginationActions}/>
                        </TableRow>
                    </TableFooter>
                </Table>
            </Paper>
        </div>

    )
}

export default connect(stateToProps)(AllLogs);
