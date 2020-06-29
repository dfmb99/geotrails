import React, {FC, useEffect, useState} from 'react';
import './Reports.css'
import {RouteComponentProps} from "react-router";
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {connect} from "react-redux";
import {Paper, Table, TableBody, TableCell, TableFooter, TableHead, TablePagination, TableRow} from "@material-ui/core";
import {Report} from "../../http/httpTypes";
import {getReports} from "../../http/http";
import {AiOutlineEye} from "react-icons/all";

interface IProps extends RouteComponentProps<any>, StateProps {
}

const Reports : FC<IProps> = (props) => {

    const [rows, setRows] = useState<Report[]>([])
    const [page, setPage] = useState<number>(0)
    const [nElements, setNElements] = useState<number>(10)
    const [total, setTotal] = useState<number>(0)

    useEffect(() => {
        if(props.token !== '')
            if(props.role > 2)
            getReports(props.token, page, nElements, props.idiom.idiom).then(
                response => {
                    setRows(response.data.content)
                    setTotal(response.data.total)
                }
            )
            else
                getReports(props.token, page, nElements, props.idiom.idiom, 'owner', props.user).then(
                    response => {
                        setRows(response.data.content)
                        setTotal(response.data.total)
                    }
                )
    }, [page, props.token, nElements])

    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setNElements(parseInt(event.target.value, 10))
    }

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    const goto = (id: number | undefined) => {
        props.history.push('/report/' + id)
    }

    return (
        <div className='reports-wrapper'>
            {props.role > 2 ?
                <p className='reports-intro-wrapper'>{props.idiom.reports.intro}</p>
            :
                <p className='reports-intro-wrapper'>{props.idiom.reports.getMineIntro}</p>
            }
            <Paper>
                <Table stickyHeader>
                    <TableHead>
                        <TableRow className='reports-head-wrapper'>
                            <TableCell style={{width: '5%'}}/>
                            <TableCell>ID</TableCell>
                            <TableCell>{props.idiom.reports.owner}</TableCell>
                            <TableCell>{props.idiom.reports.status}</TableCell>
                            <TableCell>{props.idiom.reports.type}</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {rows.map((r) => (
                            <TableRow className='reports-body-wrapper'>
                                <TableCell className='table-cell-button' onClick={() => goto(r.id)}><AiOutlineEye/></TableCell>
                                <TableCell>{r.id}</TableCell>
                                <TableCell>{r.owner}</TableCell>
                                <TableCell>{r.status}</TableCell>
                                <TableCell>{r.type}</TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                    <TableFooter>
                        <TableRow>
                            <TablePagination onChangePage={changePage} count={total}
                                             rowsPerPageOptions={[10, 20, 25]} rowsPerPage={nElements} page={page}
                                             labelRowsPerPage={props.idiom.reports.rowsPerPage}
                                             onChangeRowsPerPage={changePageSize} className='table-head-cells-wrapper'/>
                        </TableRow>
                    </TableFooter>
                </Table>
            </Paper>
        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(Reports);
  